import React from 'react';
import { NavLink } from 'react-router-dom';
import { motion, AnimatePresence } from 'framer-motion';
import {
  FiHome,
  FiUsers,
  FiGrid,
  FiFileText,
  FiCreditCard,
  FiZap,
  FiChevronLeft,
  FiChevronRight,
} from 'react-icons/fi';
import { useSidebar } from '../../context/SidebarContext';
import './Sidebar.css';

const menuItems = [
  { path: '/dashboard',  label: 'Tableau de bord', icon: FiHome },
  { path: '/locataires', label: 'Locataires',       icon: FiUsers },
  { path: '/logements',  label: 'Logements',        icon: FiGrid },
  { path: '/contrats',   label: 'Contrats',         icon: FiFileText },
  { path: '/paiements',  label: 'Paiements',        icon: FiCreditCard },
  { path: '/charges',    label: 'Charges',          icon: FiZap },
];

const sidebarVariants = {
  expanded:  { width: '240px', transition: { duration: 0.32, ease: [0.22, 1, 0.36, 1] } },
  collapsed: { width: '64px',  transition: { duration: 0.28, ease: [0.22, 1, 0.36, 1] } },
};

const labelVariants = {
  expanded:  { opacity: 1, x: 0, width: 'auto', transition: { duration: 0.18, delay: 0.08 } },
  collapsed: { opacity: 0, x: -8, width: 0,     transition: { duration: 0.1 } },
};

function Sidebar() {
  const { isExpanded, toggleSidebar } = useSidebar();
  const state = isExpanded ? 'expanded' : 'collapsed';

  return (
    <motion.aside
      className="sidebar"
      initial="expanded"
      animate={state}
      variants={sidebarVariants}
    >
      {/* Toggle */}
      <motion.button
        className="sidebar-toggle"
        onClick={toggleSidebar}
        whileHover={{ scale: 1.08 }}
        whileTap={{ scale: 0.93 }}
        title={isExpanded ? 'Réduire' : 'Agrandir'}
      >
        {isExpanded
          ? <FiChevronLeft size={13} />
          : <FiChevronRight size={13} />
        }
      </motion.button>

      {/* Section label */}
      <AnimatePresence mode="wait">
        {isExpanded && (
          <motion.div
            className="sidebar-brand"
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            transition={{ duration: 0.15 }}
          >
            <span className="sidebar-brand-label">Navigation</span>
          </motion.div>
        )}
      </AnimatePresence>

      {/* Nav */}
      <nav className="sidebar-nav">
        {menuItems.map((item) => {
          const Icon = item.icon;
          return (
            <NavLink
              key={item.path}
              to={item.path}
              className={({ isActive }) =>
                isActive ? 'sidebar-link active' : 'sidebar-link'
              }
              title={!isExpanded ? item.label : ''}
            >
              <div className="sidebar-icon">
                <Icon size={16} />
              </div>

              <AnimatePresence mode="wait">
                {isExpanded && (
                  <motion.span
                    className="sidebar-label"
                    variants={labelVariants}
                    initial="collapsed"
                    animate="expanded"
                    exit="collapsed"
                  >
                    {item.label}
                  </motion.span>
                )}
              </AnimatePresence>
            </NavLink>
          );
        })}
      </nav>

      {/* Footer */}
      <div className="sidebar-footer">
        <AnimatePresence mode="wait">
          {isExpanded && (
            <motion.p
              className="sidebar-version"
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              transition={{ duration: 0.15 }}
            >
              LocAndry v2.0
            </motion.p>
          )}
        </AnimatePresence>
      </div>
    </motion.aside>
  );
}

export default Sidebar;