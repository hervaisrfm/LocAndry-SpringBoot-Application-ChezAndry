import React from 'react';
import { motion } from 'framer-motion';

/**
 * FadeIn — anime un bloc en fondu + glissement
 * Props:
 *  direction : 'up' | 'down' | 'left' | 'right' | 'none'  (défaut: 'up')
 *  delay     : number en secondes                          (défaut: 0)
 *  duration  : number en secondes                          (défaut: 0.4)
 */
function FadeIn({ children, delay = 0, direction = 'up', duration = 0.4 }) {
  const offsets = {
    up:    { y: 18,  x: 0  },
    down:  { y: -18, x: 0  },
    left:  { x: 18,  y: 0  },
    right: { x: -18, y: 0  },
    none:  { x: 0,   y: 0  },
  };

  const initial = offsets[direction] ?? offsets.up;

  return (
    <motion.div
      initial={{ opacity: 0, ...initial }}
      animate={{ opacity: 1, x: 0, y: 0 }}
      transition={{
        duration,
        delay,
        ease: [0.22, 1, 0.36, 1],
      }}
    >
      {children}
    </motion.div>
  );
}

export default FadeIn;