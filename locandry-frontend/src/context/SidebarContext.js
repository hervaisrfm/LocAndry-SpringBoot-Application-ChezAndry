import React, { createContext, useState, useContext, useCallback } from 'react';

const SidebarContext = createContext(null);

/**
 * useSidebar — hook pour consommer le contexte Sidebar
 * Retourne : { isExpanded, toggleSidebar, collapseSidebar, expandSidebar }
 */
export function useSidebar() {
  const ctx = useContext(SidebarContext);
  if (!ctx) throw new Error('useSidebar doit être utilisé dans un <SidebarProvider>');
  return ctx;
}

/**
 * SidebarProvider — fournit l'état de la sidebar à toute l'arborescence
 * Placez-le autour de <MainLayout> ou de <App>
 */
export function SidebarProvider({ children, defaultExpanded = true }) {
  const [isExpanded, setIsExpanded] = useState(defaultExpanded);

  const toggleSidebar  = useCallback(() => setIsExpanded((v) => !v),  []);
  const collapseSidebar = useCallback(() => setIsExpanded(false), []);
  const expandSidebar   = useCallback(() => setIsExpanded(true),  []);

  return (
    <SidebarContext.Provider value={{ isExpanded, toggleSidebar, collapseSidebar, expandSidebar }}>
      {children}
    </SidebarContext.Provider>
  );
}