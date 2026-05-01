import React from 'react';
import { useInView } from 'react-intersection-observer';
import { motion } from 'framer-motion';

/**
 * ScrollAnimation — déclenche une animation quand l'élément entre dans le viewport
 * Props:
 *  direction  : 'up' | 'down' | 'left' | 'right' | 'none'  (défaut: 'up')
 *  delay      : number en secondes                           (défaut: 0)
 *  duration   : number en secondes                           (défaut: 0.5)
 *  threshold  : fraction visible avant déclenchement         (défaut: 0.15)
 */
function ScrollAnimation({
  children,
  delay     = 0,
  direction = 'up',
  duration  = 0.5,
  threshold = 0.15,
}) {
  const [ref, inView] = useInView({ triggerOnce: true, threshold });

  const offsets = {
    up:    { y: 32,  x: 0  },
    down:  { y: -32, x: 0  },
    left:  { x: 32,  y: 0  },
    right: { x: -32, y: 0  },
    none:  { x: 0,   y: 0  },
  };

  const initial = offsets[direction] ?? offsets.up;

  return (
    <motion.div
      ref={ref}
      initial={{ opacity: 0, ...initial }}
      animate={inView
        ? { opacity: 1, x: 0, y: 0 }
        : { opacity: 0, ...initial }
      }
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

export default ScrollAnimation;