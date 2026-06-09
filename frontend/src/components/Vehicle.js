import React from 'react';

const Vehicle = ({ data }) => {
  let x = data.position.x;
  let y = data.position.y;
  let angle = data.angle || 0;
  
  const typeClass = data.type.toLowerCase();

  return (
    <div 
      className={`vehicle ${typeClass}`} 
      style={{ 
        left: `${x}px`, 
        top: `${y}px`,
        transform: `translate(-50%, -50%) rotate(${angle}deg)`
      }}
    >
      <div className="intent-marker">{data.intent === 'LEFT' ? 'L' : data.intent === 'RIGHT' ? 'R' : ''}</div>
    </div>
  );
};

export default Vehicle;