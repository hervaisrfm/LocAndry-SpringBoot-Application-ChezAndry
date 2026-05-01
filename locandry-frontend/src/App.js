import React, { useEffect } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import Login from './pages/auth/Login';
import Register from './pages/auth/Register';
import MainLayout from './components/layouts/MainLayout';
import Dashboard from './pages/dashboard/Dashboard';
import LocataireList from './pages/locataires/LocataireList';
import LogementList from './pages/logements/LogementList';
import ContratList from './pages/contrats/ContratList';
import PaiementList from './pages/paiements/PaiementList';
import ChargeList from './pages/charges/ChargeList';
import { getCurrentUser } from './services/authService';
import { setupTokenExpirationCheck } from './utils/tokenChecker';
import './App.css';

function PrivateRoute({ children }) {
  const user = getCurrentUser();
  return user ? children : <Navigate to="/login" />;
}

function App() {
  useEffect(() => {
    const cleanup = setupTokenExpirationCheck(() => {
      window.dispatchEvent(new CustomEvent('auth:session-expired'));
    });
    return cleanup;
  }, []);

  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        
        <Route path="/" element={
          <PrivateRoute>
            <MainLayout />
          </PrivateRoute>
        }>
          <Route index element={<Navigate to="/dashboard" />} />
          <Route path="dashboard" element={<Dashboard />} />
          <Route path="locataires" element={<LocataireList />} />
          <Route path="logements" element={<LogementList />} />
          <Route path="contrats" element={<ContratList />} />
          <Route path="paiements" element={<PaiementList />} />
          <Route path="charges" element={<ChargeList />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;