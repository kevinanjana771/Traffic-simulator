import React, { useState, useEffect } from 'react';
import Map from './components/Map';
import { fetchTrafficStatus } from './api';
import './styles/App.css';

const App = () => {
  const [data, setData] = useState({ vehicles: [], lights: [], pedestrians: [] });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const interval = setInterval(async () => {
      const status = await fetchTrafficStatus();
      setData(status);
      setLoading(false);
    }, 50);

    return () => clearInterval(interval);
  }, []);

  return (
    <div className="app-container">
      <div className="sidebar">
        <h1>Smart City Sim</h1>
        
        <div className="stat-box">
          <div className="stat-label">Active Vehicles</div>
          <div className="stat-value">{data.vehicles.length}</div>
        </div>

        <div className="stat-box">
          <div className="stat-label">Traffic Lights</div>
          <div className="stat-value">{data.lights.length}</div>
        </div>

        <div className="stat-box">
          <div className="stat-label">System Status</div>
          <div className="stat-value" style={{color: '#34c759', fontSize: '1rem'}}>
            {loading ? 'Connecting...' : 'Live'}
          </div>
        </div>

        <div className="stat-box">
          <div className="stat-label">Active Pedestrians</div>
          <div className="stat-value">{data.pedestrians ? data.pedestrians.length : 0}</div>
        </div>
        
        <div style={{marginTop: 'auto', fontSize: '0.8rem', color: '#666'}}>
            Built with Java Spring Boot & React
        </div>
      </div>

      <div className="main-view">
        <Map vehicles={data.vehicles} lights={data.lights} pedestrians={data.pedestrians} />
      </div>
    </div>
  );
};

export default App;