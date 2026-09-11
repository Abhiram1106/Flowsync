package com.flowsync.config;
import java.util.concurrent.atomic.LongAdder;
import org.springframework.stereotype.Component;
@Component
public class IngestionMetrics {
 private final LongAdder received=new LongAdder(),valid=new LongAdder(),rejected=new LongAdder(),duplicate=new LongAdder();
 public void received(){received.increment();}public void valid(){valid.increment();}
 public void rejected(){rejected.increment();}public void duplicate(){duplicate.increment();}
 public Snapshot snapshot(){return new Snapshot(received.sum(),valid.sum(),rejected.sum(),duplicate.sum());}
 public record Snapshot(long received,long valid,long rejected,long duplicate){}
}
