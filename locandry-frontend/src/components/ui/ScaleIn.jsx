import React from 'react';
import { motion } from 'framer-motion';

/**
 * ScaleIn — anime un bloc en zoom + fondu
 * Props:
 *  delay    : number en secondes  (défaut: 0)
 *  duration : number en secondes  (défaut: 0.3)
 */
function ScaleIn({ children, delay = 0, duration = 0.3 }) {
  return (
    <motion.div
      initial={{ scale: 0.88, opacity: 0 }}
      animate={{ scale: 1,    opacity: 1 }}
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

export default ScaleIn;