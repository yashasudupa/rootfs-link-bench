import React from 'react';
import ReactDOM from 'react-dom/client';
import 'leaflet/dist/leaflet.css';
import App from './App';
import './index.css';
import { resetDemoStateToDefault } from './utils/demoReset';

// Automatically reset all demo state, assets, and grievance tracker on app start
resetDemoStateToDefault({ notify: false });

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
);
