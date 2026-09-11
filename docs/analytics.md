# FlowSync analytics

These are FlowSync's internal metrics, not an industry standard or an AI prediction.
Every figure is calculated from persisted run documents. A missing duration, timestamp
or sample is never replaced with an invented execution measurement.

## Policy and data windows

Thresholds and weights are declared under `flowsync.analytics` in application.yml.
The incident threshold is `flowsync.incident.failure-threshold` (default 3).
`AnalyticsCalculator` is a deterministic function of history, evaluation time and
policy; `AnalyticsService` selects bounded indexed history windows. It fetches the
last 200 runs for streaks, the last 20 eligible success/failure runs from 30 days,
and the last 23 successful runs for duration analysis. Their union prevents a busy
pipeline's queued/cancelled runs from crowding out eligible health samples.

Rates returned by the API are fractions in [0,1], not percentages. Clients multiply
by 100 for display. Health score is a nullable integer in [0,100]. Aggregate project,
dashboard and environment health is the arithmetic mean of available pipeline
scores, rounded to one decimal; it is null when none are available. Pipelines with
insufficient samples are excluded from that mean, not assigned zero.

## Health score

Use the latest 20 SUCCESS/FAILED runs with a known startedAt within the last 30 days.
At least five are required. Otherwise the API returns score=null,
band=INSUFFICIENT_DATA and the real sampleSize.

For an eligible window:

- successRate = successes / window size.
- recentRate = successes among the last five eligible runs / min(5, window size).
- durationFactor = 1.00 at ratio <=1.10; 0.60 at <=1.25; 0.30 at <=1.50; otherwise 0.
- Use ratio 1.0 only when duration comparison is unavailable; this is a scoring
  fallback, never an invented duration displayed as measured data.
- streakPenalty = min(currentFailureStreak, 5) × 5.
- raw = successRate × 55 + recentRate × 25 + durationFactor × 20 − streakPenalty.
- score = round(clamp(raw, 0, 100)).

Bands are EXCELLENT 95–100, HEALTHY 80–94, WARNING 60–79, CRITICAL 0–59.
The response includes contributing rates, duration factor, penalty and sample size.

Worked example: 16 successes from 20 runs, four successes from the newest five,
no duration regression and a current failure streak of one give:
0.8×55 + 0.8×25 + 1×20 − 5 = **79 (WARNING)**.
Twenty successful runs without regression score 100. Four runs return insufficient
data regardless of their outcomes. Twenty failures clamp to zero.

## Failure streak

Walk terminal runs newest first. Here terminal explicitly includes SUCCESS,
FAILED, CANCELLED and SKIPPED: cancellation/skipping breaks a failure streak;
QUEUED, IN_PROGRESS and UNKNOWN are excluded from this walk. This distinction is
intentional; health and duration completion windows use SUCCESS/FAILED only.

The current streak counts leading FAILED runs. The longest streak is the longest
sequence of failures among the last 200 runs. Return IDs and actual start times of
the most recent success/failure. Missing start times remain null.

Example, newest first: FAILED, FAILED, SUCCESS, FAILED, FAILED, FAILED gives
currentFailureStreak=2 and longestFailureStreak=3.

## Duration regression

Rank successful runs newest first. Current duration is the median of ranks 1–3;
all three need valid durations. Baseline is the median of available durations from
ranks 4–23; require at least five. Missing values do not shift later runs into the
current three. A zero baseline returns unavailable, preventing division by zero.

- ratio = current / baseline.
- percentage = (ratio − 1) × 100.
- regressed only when percentage >=50 and current − baseline >=30 seconds.

Medians reduce the influence of a single stuck execution. Example: a 60-second
baseline and current durations 120, 150, 180 give current=150, ratio=2.5 and
percentage=150: regressed=true. A 2-second baseline and 4-second current median
give +100%, but regressed=false because the increase is only two seconds.

## Incidents and recovery

Three consecutive failed runs open an incident, using the first and latest actual
failure identities and timestamps. Another distinct failed run updates the active
incident. A success resolves the active incident automatically. Manual
acknowledgement/resolution records actor/time and an audit entry; illegal transitions
return 409. Notes are bounded and attributed to the authenticated author.

Run identity is `(pipelineId, externalRunId)`: attempts update that document. The
run's current persisted result drives analytics; a separate immutable history of
attempt-level analytic samples is not claimed.

Recovery occurs when a success follows a terminal failure streak. Downtime is the
successful run's completedAt minus the first failure's startedAt. Missing or inverted
timestamps make recovery duration unavailable; no fabricated downtime is emitted.
Example: first failure at 10:00 and successful completion at 11:42 gives 6120 seconds.

Pending effects are persisted with each accepted transition. Workers serialize
post-processing through a versioned pipeline write and choose the oldest pending
run for that pipeline. Incident evaluation precedes recovery detection, notification
creation and finally WebSocket broadcasting. Notification effect keys and the active
incident unique index prevent duplicate persisted effects on transaction retries.
The recovery scheduler revisits pending work every 15 seconds after failures/restarts.
WebSocket delivery itself is best effort: reconnecting clients reload persisted state.

## Long-running detection

Every 60 seconds, inspect in-progress runs with known start times. Threshold is
max(2 × available baseline median, 600 seconds). A run must exceed the threshold.
The notification and longRunningNotified flag are committed in one transaction.
Subsequent scans do not repeat the event for that attempt; a higher attempt resets
the flag. Never substitute elapsed wall time for a completed duration.

## Activity and timestamps

The dashboard timeline merges persisted run metadata logs, incident transitions,
recovery/long-running notifications and rejected webhook audit rows. Log entries use
their recording timestamp; displayed run start/completion timestamps retain provider
values. Daily trend buckets use UTC and count actual SUCCESS/FAILED runs; an empty
date bucket is a true zero count.

An internal orderingAt field sorts a newly queued run before older completed runs
when GitHub has not supplied a start time. It uses the provider start time when
available and otherwise the first receipt time. It is not exposed as a measured
startedAt and is not used to invent a duration.

## Verification status

`AnalyticsCalculatorTest` covers all health bands, insufficient samples, empty and
alternating streaks, cancellation boundaries, duration sample/absolute floors and
recovery arithmetic. `IncidentNotificationIT` covers opening, acknowledgement,
notes, automatic resolution and recovery notifications against MongoDB.
The test files exist; execution status is recorded honestly in BUILD_STATE.md.
