import React from 'react';

const TrafficLight = ({ light, style }) => {
  const getRotation = (dir) => {
    switch(dir) {
      case 'SOUTH': return 'rotate(180deg)';
      case 'EAST': return 'rotate(90deg)';
      case 'WEST': return 'rotate(-90deg)';
      default: return 'none';
    }
  };

  const finalStyle = {
    ...style,
    transform: getRotation(light.controlsDirection)
  };

  const renderArrow = (type) => {
    switch(type) {
      case 'LEFT': return '↰';
      case 'RIGHT': return '↱';
      case 'STRAIGHT': return '↑';
      default: return '';
    }
  };

  return (
    <div className={`traffic-light-container type-${light.type.toLowerCase()}`} style={finalStyle}>
      <div className="timer-display small">{light.timer}</div>
      <div className={`traffic-light state-${light.state.toLowerCase()}`}>
        <div className={`light-bulb ${light.state.toLowerCase()}`}>
          <span className="arrow-overlay">{renderArrow(light.type)}</span>
        </div>
      </div>
    </div>
  );
};

export default TrafficLight;