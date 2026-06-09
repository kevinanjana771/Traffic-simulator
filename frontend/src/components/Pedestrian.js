import React from 'react';

const Pedestrian = ({ pedestrian }) => {
  const { position, direction } = pedestrian;
  
  const style = {
    left: `${position.x}px`,
    top: `${position.y}px`,
  };

  return (
    <div className={`pedestrian dir-${direction.toLowerCase()}`} style={style}>
      <div className="pedestrian-body"></div>
    </div>
  );
};

export default Pedestrian;
