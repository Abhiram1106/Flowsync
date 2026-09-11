import ReactDOM from 'react-dom/client';
const root = ReactDOM.createRoot(document.getElementById('root')!);
void import('./App')
  .then(({ default: App }) => root.render(<App />))
  .catch(() => {
    root.render(
      <main style={{ fontFamily: 'system-ui', maxWidth: 640, margin: '80px auto', padding: 24 }}>
        <h1>FlowSync could not start</h1>
        <p>
          Check that this installation uses HTTPS and that the configured API and live-alert
          addresses are valid. Contact your installation administrator if the problem continues.
        </p>
        <button onClick={() => window.location.reload()}>Reload page</button>
      </main>,
    );
  });
