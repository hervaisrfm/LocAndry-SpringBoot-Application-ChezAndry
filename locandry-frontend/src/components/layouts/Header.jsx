import React from 'react';
import { motion } from 'framer-motion';
import { useNavigate } from 'react-router-dom';
import { logout, getCurrentUser } from '../../services/authService';
import { FiLogOut, FiUser } from 'react-icons/fi';
import NotificationDropdown from '../ui/NotificationDropdown';
import logo from '../../assets/logos/Cite.jpg';
import './Header.css';

function Header() {
  const navigate = useNavigate();
  const user = getCurrentUser();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <motion.header
      className="header"
      initial={{ y: -64, opacity: 0 }}
      animate={{ y: 0, opacity: 1 }}
      transition={{ duration: 0.42, ease: [0.22, 1, 0.36, 1] }}
    >
      {/* ── Left: Logo + Brand ── */}
      <div className="header-left">
        <motion.img
          src={logo}
          alt="LocAndry logo"
          className="logo"
          initial={{ scale: 0.75, opacity: 0 }}
          animate={{ scale: 1, opacity: 1 }}
          transition={{ duration: 0.32, ease: 'backOut' }}
        />
        <motion.h1
          initial={{ opacity: 0, x: -10 }}
          animate={{ opacity: 1, x: 0 }}
          transition={{ duration: 0.3, delay: 0.12 }}
        >
          LocAndry
        </motion.h1>
      </div>

      {/* ── Right: Actions ── */}
      <motion.div
        className="header-right"
        initial={{ opacity: 0, x: 18 }}
        animate={{ opacity: 1, x: 0 }}
        transition={{ duration: 0.35, delay: 0.18 }}
      >
        <NotificationDropdown />

        <div className="header-divider" />

        <div className="user-info">
          <FiUser size={14} />
          <span className="user-name">
            {user?.prenom} {user?.nom}
          </span>
        </div>

        <motion.button
          className="btn-logout"
          onClick={handleLogout}
          whileHover={{ scale: 1.02 }}
          whileTap={{ scale: 0.97 }}
          title="Se déconnecter"
        >
          <FiLogOut size={14} />
          <span>Déconnexion</span>
        </motion.button>
      </motion.div>
    </motion.header>
  );
}

export default Header;