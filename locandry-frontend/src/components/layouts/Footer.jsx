import React, { useEffect, useRef, useState } from 'react';
import './Footer.css';

function Footer() {
  const currentYear = new Date().getFullYear();
  const [isVisible, setIsVisible] = useState(false);
  const footerRef = useRef(null);

  useEffect(() => {
    const observer = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting) {
          setIsVisible(true);
          observer.disconnect();
        }
      },
      { threshold: 0.15 }
    );

    if (footerRef.current) observer.observe(footerRef.current);
    return () => observer.disconnect();
  }, []);

  const anim = isVisible ? 'animate' : '';

  return (
    <footer ref={footerRef} className="footer">
      {/* ── Main grid ── */}
      <div className={`footer-content ${anim}`}>

        {/* Col 1 — Brand */}
        <div className="footer-section">
          <span className="footer-brand-name">LocAndry</span>
          <p className="footer-tagline">
            La gestion locative intelligente, pensée pour les propriétaires modernes.
          </p>
          <div className="footer-badges">
            <span className="footer-badge">🏠 Gestion locative</span>
            <span className="footer-badge">🇲🇬 Madagascar</span>
          </div>
        </div>

        {/* Col 2 — Contact */}
        <div className="footer-section">
          <h4>Contact</h4>
          <p className="footer-link">contact@locandry.com</p>
          <p className="footer-link">+261 32 12 345 67</p>
          <p className="footer-link">Antananarivo, Madagascar</p>
        </div>

        {/* Col 3 — Horaires */}
        <div className="footer-section">
          <h4>Horaires</h4>
          <p className="footer-link">Lun – Ven &nbsp; 8h – 17h</p>
          <p className="footer-link">Samedi &nbsp;&nbsp;&nbsp; 8h – 12h</p>
          <p className="footer-link">Dimanche &nbsp; Fermé</p>
        </div>
      </div>

      {/* ── Bottom bar ── */}
      <div className={`footer-bottom ${anim}`}>
        <p>&copy; {currentYear} LOCANDRY — Tous droits réservés</p>
        <div className="footer-bottom-right">
          <p>Confidentialité</p>
          <div className="footer-dot" />
          <p>Conditions d'utilisation</p>
          <div className="footer-dot" />
          <p>v2.0.0</p>
        </div>
      </div>
    </footer>
  );
}

export default Footer;