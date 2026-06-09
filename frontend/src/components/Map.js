import React from 'react';
import '../styles/Map.css';
import Vehicle from './Vehicle';
import TrafficLight from './TrafficLight';
import Pedestrian from './Pedestrian';

const Map = ({ vehicles, lights, pedestrians }) => {
  return (
    <div className="map-container">
      <div className="utility-grid"></div>
      
      {/* Road Infrastructure & Slip Lanes */}
      <div className="road-vertical"></div>
      <div className="road-horizontal"></div>
      <div className="intersection"></div>

      <div className="slip-lane tl"></div>
      <div className="slip-lane tr"></div>
      <div className="slip-lane bl"></div>
      <div className="slip-lane br"></div>
      
      {/* Lane Dividers - 3 Lanes LHT */}
      {/* Northbound (Bottom) */}
      <div className="lane-divider-v dashed-long" style={{ left: '420px', bottom: '0', height: '335px' }}></div>
      <div className="lane-divider-v dashed-long" style={{ left: '460px', bottom: '0', height: '335px' }}></div>
      
      {/* Southbound (Top) */}
      <div className="lane-divider-v dashed-long" style={{ left: '540px', top: '0', height: '335px' }}></div>
      <div className="lane-divider-v dashed-long" style={{ left: '580px', top: '0', height: '335px' }}></div>

      {/* Eastbound (Left) */}
      <div className="lane-divider-h dashed-long-h" style={{ top: '420px', left: '0', width: '335px' }}></div>
      <div className="lane-divider-h dashed-long-h" style={{ top: '460px', left: '0', width: '335px' }}></div>

      {/* Westbound (Right) */}
      <div className="lane-divider-h dashed-long-h" style={{ top: '540px', right: '0', width: '335px' }}></div>
      <div className="lane-divider-h dashed-long-h" style={{ top: '580px', right: '0', width: '335px' }}></div>
      
      {/* Outgoing Dashed Lines */}
      <div className="lane-divider-v dashed-long" style={{ left: '540px', bottom: '0', height: '335px' }}></div>
      <div className="lane-divider-v dashed-long" style={{ left: '580px', bottom: '0', height: '335px' }}></div>
      <div className="lane-divider-v dashed-long" style={{ left: '420px', top: '0', height: '335px' }}></div>
      <div className="lane-divider-v dashed-long" style={{ left: '460px', top: '0', height: '335px' }}></div>
      
      <div className="lane-divider-h dashed-long-h" style={{ top: '540px', left: '0', width: '335px' }}></div>
      <div className="lane-divider-h dashed-long-h" style={{ top: '580px', left: '0', width: '335px' }}></div>
      <div className="lane-divider-h dashed-long-h" style={{ top: '420px', right: '0', width: '335px' }}></div>
      <div className="lane-divider-h dashed-long-h" style={{ top: '460px', right: '0', width: '335px' }}></div>

      {/* Stop Lines - Fixed for LHT */}
      <div className="stop-line-h" style={{ top: '620px', left: '380px', width: '120px' }}></div>
      <div className="stop-line-h" style={{ top: '380px', left: '500px', width: '120px' }}></div>
      <div className="stop-line-v" style={{ left: '620px', top: '500px', height: '120px' }}></div>
      <div className="stop-line-v" style={{ left: '380px', top: '380px', height: '120px' }}></div>

      {/* Central Double Lines */}
      <div className="center-line-v" style={{ left: '498px', height: '335px', top: '0' }}></div>
      <div className="center-line-v" style={{ left: '498px', height: '335px', bottom: '0', top: 'auto' }}></div>
      <div className="center-line-h" style={{ top: '498px', width: '335px', left: '0' }}></div>
      <div className="center-line-h" style={{ top: '498px', width: '335px', right: '0', left: 'auto' }}></div>

      {/* Lane Markings Indicators (3 Lanes) */}
      <div className="lane-arrow left-arrow" style={{ top: '640px', left: '385px' }}>↰</div>
      <div className="lane-arrow straight-arrow" style={{ top: '640px', left: '425px' }}>↑</div>
      <div className="lane-arrow right-arrow" style={{ top: '640px', left: '465px' }}>↱</div>

      <div className="lane-arrow left-arrow" style={{ top: '340px', left: '600px', transform:'rotate(180deg)' }}>↰</div>
      <div className="lane-arrow straight-arrow" style={{ top: '340px', left: '560px', transform:'rotate(180deg)' }}>↑</div>
      <div className="lane-arrow right-arrow" style={{ top: '340px', left: '520px', transform:'rotate(180deg)' }}>↱</div>
      
      <div className="lane-arrow left-arrow" style={{ top: '385px', left: '340px', transform:'rotate(90deg)' }}>↰</div>
      <div className="lane-arrow straight-arrow" style={{ top: '425px', left: '340px', transform:'rotate(90deg)' }}>↑</div>
      <div className="lane-arrow right-arrow" style={{ top: '465px', left: '340px', transform:'rotate(90deg)' }}>↱</div>

      <div className="lane-arrow left-arrow" style={{ top: '600px', left: '640px', transform:'rotate(-90deg)' }}>↰</div>
      <div className="lane-arrow straight-arrow" style={{ top: '560px', left: '640px', transform:'rotate(-90deg)' }}>↑</div>
      <div className="lane-arrow right-arrow" style={{ top: '520px', left: '640px', transform:'rotate(-90deg)' }}>↱</div>

      {/* Render Pedestrians */}
      {/* (pedestrians || []).map(p => (
        <Pedestrian key={p.id} pedestrian={p} />
      )) */}

      {/* Render Vehicles */}
      {vehicles.map(v => (
        <Vehicle key={v.id} data={v} />
      ))}

      {/* Render Lights - Positioned on the FAR side of entry */}
      {lights.map(light => {
        let style = {};
        const dir = light.controlsDirection;
        const type = light.type;
        
        if (dir === 'NORTH') {
          style = { top: '345px', left: (type==='LEFT'?385:type==='STRAIGHT'?425:465) + 'px' };
        } else if (dir === 'SOUTH') {
          style = { top: '615px', left: (type==='LEFT'?595:type==='STRAIGHT'?555:515) + 'px' };
        } else if (dir === 'EAST') {
          style = { left: '625px', top: (type==='LEFT'?385:type==='STRAIGHT'?425:465) + 'px' };
        } else if (dir === 'WEST') {
          style = { left: '335px', top: (type==='LEFT'?595:type==='STRAIGHT'?555:515) + 'px' };
        }

        return <TrafficLight key={light.id} light={light} style={style} />;
      })}
    </div>
  );
};

export default Map;