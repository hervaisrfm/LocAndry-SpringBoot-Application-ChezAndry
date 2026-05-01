import React, { useState, useEffect } from 'react';
import { Outlet, useLocation, useNavigate } from 'react-router-dom';
import { motion, AnimatePresence } from 'framer-motion';
import Header from './Header';
import Sidebar from './Sidebar';
import Footer from './Footer';
import ReconnectModal from '../ui/ReconnectModal';
import { SidebarProvider, useSidebar } from '../../context/SidebarContext';
import './MainLayout.css';

/* ── Contenu interne (accès au contexte Sidebar) ── */
function LayoutInner() {
  const { isExpanded } = useSidebar();
  const location = useLocation();
  const [showReconnectModal, setShowReconnectModal] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    const handleSessionExpired = () => {
      setShowReconnectModal(true);
    };

    window.addEventListener('auth:session-expired', handleSessionExpired);
    return () => window.removeEventListener('auth:session-expired', handleSessionExpired);
  }, []);

  const handleReconnectSuccess = () => {
    window.location.reload();
  };

  const handleCloseModal = () => {
    setShowReconnectModal(false);
    navigate('/login');
  };

  return (
    <div className="app">
      <Header />

      <div className="main-container">
        <Sidebar />

        {/* Zone de contenu avec animation de transition de page */}
        <AnimatePresence mode="wait">
          <motion.main
            key={location.pathname}
            className="content"
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: -6 }}
            transition={{ duration: 0.22, ease: [0.22, 1, 0.36, 1] }}
          >
            <Outlet />
          </motion.main>
        </AnimatePresence>
      </div>

      <Footer />

      <ReconnectModal
        isOpen={showReconnectModal}
        onClose={handleCloseModal}
        onSuccess={handleReconnectSuccess}
      />
    </div>
  );
}

/* ── Layout principal ── */
function MainLayout() {
  return (
    <SidebarProvider>
      <LayoutInner />
    </SidebarProvider>
  );
}

export default MainLayout;