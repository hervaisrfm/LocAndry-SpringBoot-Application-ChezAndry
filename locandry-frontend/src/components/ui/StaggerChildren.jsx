import React from 'react';
import { motion } from 'framer-motion';

/**
 * StaggerChildren — anime les enfants en cascade
 * Props:
 *  staggerDelay : délai entre chaque enfant en secondes  (défaut: 0.08)
 *  initialDelay : délai avant le premier enfant          (défaut: 0)
 */
function StaggerChildren({ children, staggerDelay = 0.08, initialDelay = 0 }) {
  const container = {
    hidden: { opacity: 0 },
    visible: {
      opacity: 1,
      transition: {
        staggerChildren: staggerDelay,
        delayChildren:   initialDelay,
      },
    },
  };

  const item = {
    hidden:  { opacity: 0, y: 14 },
    visible: {
      opacity: 1,
      y: 0,
      transition: { duration: 0.32, ease: [0.22, 1, 0.36, 1] },
    },
  };

  return (
    <motion.div
      variants={container}
      initial="hidden"
      animate="visible"
    >
      {React.Children.map(children, (child) =>
        child ? (
          <motion.div variants={item}>
            {child}
          </motion.div>
        ) : null
      )}
    </motion.div>
  );
}

export default StaggerChildren;