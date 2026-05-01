--
-- PostgreSQL database dump
--

\restrict OsZQ6TAK7cB3NHivqdKZod5LTGNdj1UVHoFllwjBVOZCfytJFG84bvpflWHFxet

-- Dumped from database version 18.1
-- Dumped by pg_dump version 18.1

-- Started on 2026-04-20 07:08:52

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- TOC entry 4 (class 2615 OID 2200)
-- Name: public; Type: SCHEMA; Schema: -; Owner: pg_database_owner
--

CREATE SCHEMA public;


ALTER SCHEMA public OWNER TO pg_database_owner;

--
-- TOC entry 5127 (class 0 OID 0)
-- Dependencies: 4
-- Name: SCHEMA public; Type: COMMENT; Schema: -; Owner: pg_database_owner
--

COMMENT ON SCHEMA public IS 'standard public schema';


--
-- TOC entry 239 (class 1255 OID 24757)
-- Name: update_logement_statut(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.update_logement_statut() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        -- À l'insertion d'un contrat actif, marquer le logement comme occupé
        IF NEW.statut = 'Actif' THEN
            UPDATE logement SET statut = 'Occupé' WHERE id = NEW.logement_id;
        END IF;
        RETURN NEW;
    ELSIF TG_OP = 'UPDATE' THEN
        -- Si le contrat devient inactif, libérer le logement
        IF OLD.statut = 'Actif' AND NEW.statut != 'Actif' THEN
            UPDATE logement SET statut = 'Libre' WHERE id = NEW.logement_id;
        END IF;
        RETURN NEW;
    END IF;
    RETURN NULL;
END;
$$;


ALTER FUNCTION public.update_logement_statut() OWNER TO postgres;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 220 (class 1259 OID 24578)
-- Name: charge_locataire; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.charge_locataire (
    id bigint NOT NULL,
    annee integer NOT NULL,
    date_generation timestamp(6) without time zone,
    mois integer NOT NULL,
    montant_eau numeric(10,2) NOT NULL,
    montant_elec numeric(10,2) NOT NULL,
    montant_total numeric(10,2),
    contrat_id bigint NOT NULL
);


ALTER TABLE public.charge_locataire OWNER TO postgres;

--
-- TOC entry 219 (class 1259 OID 24577)
-- Name: charge_locataire_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.charge_locataire_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.charge_locataire_id_seq OWNER TO postgres;

--
-- TOC entry 5128 (class 0 OID 0)
-- Dependencies: 219
-- Name: charge_locataire_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.charge_locataire_id_seq OWNED BY public.charge_locataire.id;


--
-- TOC entry 222 (class 1259 OID 24591)
-- Name: contrat; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.contrat (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone,
    date_debut date NOT NULL,
    date_fin date,
    etat_lieux_entree text,
    etat_lieux_sortie text,
    montant_loyer numeric(10,2) NOT NULL,
    nombre_occupants integer NOT NULL,
    statut character varying(20),
    locataire_id bigint NOT NULL,
    logement_id bigint NOT NULL,
    montant_loyer_premier_mois numeric(10,2),
    CONSTRAINT contrat_statut_check CHECK (((statut)::text = ANY ((ARRAY['Actif'::character varying, 'Terminé'::character varying, 'Résilié'::character varying])::text[])))
);


ALTER TABLE public.contrat OWNER TO postgres;

--
-- TOC entry 221 (class 1259 OID 24590)
-- Name: contrat_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.contrat_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.contrat_id_seq OWNER TO postgres;

--
-- TOC entry 5129 (class 0 OID 0)
-- Dependencies: 221
-- Name: contrat_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.contrat_id_seq OWNED BY public.contrat.id;


--
-- TOC entry 224 (class 1259 OID 24607)
-- Name: facture_jirama; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.facture_jirama (
    id bigint NOT NULL,
    annee integer NOT NULL,
    created_at timestamp(6) without time zone,
    date_facture date NOT NULL,
    mois integer NOT NULL,
    montant_eau numeric(10,2),
    montant_elec numeric(10,2),
    montant_total numeric(10,2) NOT NULL,
    numero_facture character varying(50)
);


ALTER TABLE public.facture_jirama OWNER TO postgres;

--
-- TOC entry 223 (class 1259 OID 24606)
-- Name: facture_jirama_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.facture_jirama_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.facture_jirama_id_seq OWNER TO postgres;

--
-- TOC entry 5130 (class 0 OID 0)
-- Dependencies: 223
-- Name: facture_jirama_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.facture_jirama_id_seq OWNED BY public.facture_jirama.id;


--
-- TOC entry 226 (class 1259 OID 24619)
-- Name: historique_actions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.historique_actions (
    id bigint NOT NULL,
    action character varying(100) NOT NULL,
    date_action timestamp(6) without time zone,
    details text,
    utilisateur_id bigint NOT NULL,
    utilisateur_type character varying(20) NOT NULL
);


ALTER TABLE public.historique_actions OWNER TO postgres;

--
-- TOC entry 225 (class 1259 OID 24618)
-- Name: historique_actions_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.historique_actions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.historique_actions_id_seq OWNER TO postgres;

--
-- TOC entry 5131 (class 0 OID 0)
-- Dependencies: 225
-- Name: historique_actions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.historique_actions_id_seq OWNED BY public.historique_actions.id;


--
-- TOC entry 228 (class 1259 OID 24632)
-- Name: locataire; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.locataire (
    id bigint NOT NULL,
    adresse character varying(255),
    date_creation timestamp(6) without time zone,
    email character varying(100),
    nom character varying(50) NOT NULL,
    prenom character varying(50) NOT NULL,
    telephone character varying(20)
);


ALTER TABLE public.locataire OWNER TO postgres;

--
-- TOC entry 227 (class 1259 OID 24631)
-- Name: locataire_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.locataire_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.locataire_id_seq OWNER TO postgres;

--
-- TOC entry 5132 (class 0 OID 0)
-- Dependencies: 227
-- Name: locataire_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.locataire_id_seq OWNED BY public.locataire.id;


--
-- TOC entry 230 (class 1259 OID 24642)
-- Name: logement; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.logement (
    id bigint NOT NULL,
    capacite_max integer NOT NULL,
    created_at timestamp(6) without time zone,
    description text,
    loyer_base numeric(10,2) NOT NULL,
    numero character varying(20) NOT NULL,
    statut character varying(20),
    type character varying(20) NOT NULL,
    updated_at timestamp(6) without time zone,
    CONSTRAINT logement_statut_check CHECK (((statut)::text = ANY ((ARRAY['Libre'::character varying, 'Occupé'::character varying, 'En_travaux'::character varying])::text[]))),
    CONSTRAINT logement_type_check CHECK (((type)::text = ANY ((ARRAY['Simple'::character varying, 'Intermediaire'::character varying, 'VIP'::character varying])::text[])))
);


ALTER TABLE public.logement OWNER TO postgres;

--
-- TOC entry 229 (class 1259 OID 24641)
-- Name: logement_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.logement_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.logement_id_seq OWNER TO postgres;

--
-- TOC entry 5133 (class 0 OID 0)
-- Dependencies: 229
-- Name: logement_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.logement_id_seq OWNED BY public.logement.id;


--
-- TOC entry 232 (class 1259 OID 24658)
-- Name: notification; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.notification (
    id bigint NOT NULL,
    date_creation timestamp(6) without time zone,
    est_lu boolean,
    message text NOT NULL,
    type character varying(50) NOT NULL,
    contrat_id bigint,
    CONSTRAINT notification_type_check CHECK (((type)::text = ANY ((ARRAY['Paiement_rappel'::character varying, 'Paiement_confirmation'::character varying, 'Facture_generee'::character varying])::text[])))
);


ALTER TABLE public.notification OWNER TO postgres;

--
-- TOC entry 231 (class 1259 OID 24657)
-- Name: notification_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.notification_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.notification_id_seq OWNER TO postgres;

--
-- TOC entry 5134 (class 0 OID 0)
-- Dependencies: 231
-- Name: notification_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.notification_id_seq OWNED BY public.notification.id;


--
-- TOC entry 234 (class 1259 OID 24671)
-- Name: paiement; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.paiement (
    id bigint NOT NULL,
    annee integer NOT NULL,
    date_creation timestamp(6) without time zone,
    date_paiement date,
    mode_paiement character varying(20),
    mois integer NOT NULL,
    montant numeric(10,2) NOT NULL,
    reference character varying(100),
    statut character varying(20),
    contrat_id bigint NOT NULL,
    CONSTRAINT paiement_mode_paiement_check CHECK (((mode_paiement)::text = ANY ((ARRAY['Mobile_money'::character varying, 'Espèce'::character varying])::text[]))),
    CONSTRAINT paiement_statut_check CHECK (((statut)::text = ANY ((ARRAY['Payé'::character varying, 'En_retard'::character varying, 'Impayé'::character varying])::text[])))
);


ALTER TABLE public.paiement OWNER TO postgres;

--
-- TOC entry 233 (class 1259 OID 24670)
-- Name: paiement_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.paiement_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.paiement_id_seq OWNER TO postgres;

--
-- TOC entry 5135 (class 0 OID 0)
-- Dependencies: 233
-- Name: paiement_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.paiement_id_seq OWNED BY public.paiement.id;


--
-- TOC entry 236 (class 1259 OID 24687)
-- Name: proprietaire; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.proprietaire (
    id bigint NOT NULL,
    date_inscription timestamp(6) without time zone,
    email character varying(100) NOT NULL,
    mot_de_passe character varying(255) NOT NULL,
    nom character varying(50) NOT NULL,
    prenom character varying(50) NOT NULL,
    telephone character varying(20)
);


ALTER TABLE public.proprietaire OWNER TO postgres;

--
-- TOC entry 235 (class 1259 OID 24686)
-- Name: proprietaire_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.proprietaire_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.proprietaire_id_seq OWNER TO postgres;

--
-- TOC entry 5136 (class 0 OID 0)
-- Dependencies: 235
-- Name: proprietaire_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.proprietaire_id_seq OWNED BY public.proprietaire.id;


--
-- TOC entry 238 (class 1259 OID 24699)
-- Name: recu_pdf; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.recu_pdf (
    id bigint NOT NULL,
    chemin_fichier character varying(255) NOT NULL,
    date_envoi timestamp(6) without time zone,
    date_generation timestamp(6) without time zone,
    email_envoye boolean,
    paiement_id bigint NOT NULL
);


ALTER TABLE public.recu_pdf OWNER TO postgres;

--
-- TOC entry 237 (class 1259 OID 24698)
-- Name: recu_pdf_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.recu_pdf_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.recu_pdf_id_seq OWNER TO postgres;

--
-- TOC entry 5137 (class 0 OID 0)
-- Dependencies: 237
-- Name: recu_pdf_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.recu_pdf_id_seq OWNED BY public.recu_pdf.id;


--
-- TOC entry 4902 (class 2604 OID 24581)
-- Name: charge_locataire id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.charge_locataire ALTER COLUMN id SET DEFAULT nextval('public.charge_locataire_id_seq'::regclass);


--
-- TOC entry 4903 (class 2604 OID 24594)
-- Name: contrat id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.contrat ALTER COLUMN id SET DEFAULT nextval('public.contrat_id_seq'::regclass);


--
-- TOC entry 4904 (class 2604 OID 24610)
-- Name: facture_jirama id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.facture_jirama ALTER COLUMN id SET DEFAULT nextval('public.facture_jirama_id_seq'::regclass);


--
-- TOC entry 4905 (class 2604 OID 24622)
-- Name: historique_actions id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.historique_actions ALTER COLUMN id SET DEFAULT nextval('public.historique_actions_id_seq'::regclass);


--
-- TOC entry 4906 (class 2604 OID 24635)
-- Name: locataire id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.locataire ALTER COLUMN id SET DEFAULT nextval('public.locataire_id_seq'::regclass);


--
-- TOC entry 4907 (class 2604 OID 24645)
-- Name: logement id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.logement ALTER COLUMN id SET DEFAULT nextval('public.logement_id_seq'::regclass);


--
-- TOC entry 4908 (class 2604 OID 24661)
-- Name: notification id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.notification ALTER COLUMN id SET DEFAULT nextval('public.notification_id_seq'::regclass);


--
-- TOC entry 4909 (class 2604 OID 24674)
-- Name: paiement id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.paiement ALTER COLUMN id SET DEFAULT nextval('public.paiement_id_seq'::regclass);


--
-- TOC entry 4910 (class 2604 OID 24690)
-- Name: proprietaire id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proprietaire ALTER COLUMN id SET DEFAULT nextval('public.proprietaire_id_seq'::regclass);


--
-- TOC entry 4911 (class 2604 OID 24702)
-- Name: recu_pdf id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.recu_pdf ALTER COLUMN id SET DEFAULT nextval('public.recu_pdf_id_seq'::regclass);


--
-- TOC entry 5103 (class 0 OID 24578)
-- Dependencies: 220
-- Data for Name: charge_locataire; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.charge_locataire (id, annee, date_generation, mois, montant_eau, montant_elec, montant_total, contrat_id) FROM stdin;
1	2026	2026-03-25 10:00:00	3	50000.00	166666.67	216666.67	1
2	2026	2026-03-25 10:00:00	3	100000.00	166666.67	266666.67	2
3	2026	2026-03-25 10:00:00	3	100000.00	166666.67	266666.67	3
4	2026	2026-04-20 06:39:49.432371	4	6666.67	26666.67	33333.34	1
5	2026	2026-04-20 06:39:49.448158	4	13333.34	26666.67	40000.01	2
6	2026	2026-04-20 06:39:49.464129	4	13333.34	26666.67	40000.01	3
7	2026	2026-04-20 06:39:49.471659	4	20000.01	26666.67	46666.68	4
8	2026	2026-04-20 06:39:49.488191	4	13333.34	26666.67	40000.01	5
9	2026	2026-04-20 06:39:49.495686	4	20000.01	26666.67	46666.68	6
10	2026	2026-04-20 06:39:49.511537	4	6666.67	26666.67	33333.34	7
11	2026	2026-04-20 06:39:49.529612	4	13333.34	26666.67	40000.01	8
12	2026	2026-04-20 06:39:49.543732	4	13333.34	26666.67	40000.01	9
13	2026	2026-04-20 06:39:49.543732	4	13333.34	26666.67	40000.01	10
\.


--
-- TOC entry 5105 (class 0 OID 24591)
-- Dependencies: 222
-- Data for Name: contrat; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.contrat (id, created_at, date_debut, date_fin, etat_lieux_entree, etat_lieux_sortie, montant_loyer, nombre_occupants, statut, locataire_id, logement_id, montant_loyer_premier_mois) FROM stdin;
1	2026-03-01 10:00:00	2026-03-01	\N	Bon état	\N	150000.00	1	Actif	1	1	\N
2	2026-03-01 10:30:00	2026-03-01	\N	Bon état	\N	150000.00	2	Actif	2	2	\N
3	2026-03-15 09:00:00	2026-03-15	\N	Très bon état	\N	250000.00	2	Actif	3	5	\N
4	2026-04-01 11:00:00	2026-04-01	\N	Bon état	\N	250000.00	3	Actif	4	6	\N
5	2026-05-01 14:30:00	2026-05-01	\N	Excellent état	\N	400000.00	2	Actif	5	9	\N
6	2026-06-01 09:15:00	2026-06-01	\N	Très bon état	\N	400000.00	3	Actif	6	10	\N
7	2026-07-01 10:45:00	2026-07-01	\N	Bon état	\N	150000.00	1	Actif	7	4	\N
8	2026-08-15 13:20:00	2026-08-15	\N	Bon état	\N	250000.00	2	Actif	8	8	\N
9	2026-09-01 08:30:00	2026-09-01	\N	État correct	\N	150000.00	2	Actif	9	12	\N
10	2026-10-01 15:00:00	2026-10-01	\N	Très bon état	\N	250000.00	2	Actif	10	14	\N
11	2025-07-01 09:00:00	2025-07-01	2026-06-30	Bon état	\N	150000.00	1	Terminé	11	3	\N
12	2025-08-01 10:00:00	2025-08-01	2026-07-31	Bon état	\N	250000.00	2	Terminé	12	7	\N
13	2025-09-01 11:30:00	2025-09-01	2026-08-31	Excellent état	\N	400000.00	3	Terminé	1	11	\N
14	2025-10-01 14:00:00	2025-10-01	2026-09-30	Bon état	\N	150000.00	1	Terminé	2	13	\N
15	2025-11-01 09:45:00	2025-11-01	2026-10-31	Très bon état	\N	250000.00	2	Terminé	3	15	\N
\.


--
-- TOC entry 5107 (class 0 OID 24607)
-- Dependencies: 224
-- Data for Name: facture_jirama; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.facture_jirama (id, annee, created_at, date_facture, mois, montant_eau, montant_elec, montant_total, numero_facture) FROM stdin;
1	2025	\N	2025-03-25	3	\N	\N	950000.00	JIR-2025-03
2	2025	\N	2025-04-28	4	\N	\N	920000.00	JIR-2025-04
3	2025	\N	2025-05-27	5	\N	\N	880000.00	JIR-2025-05
4	2025	\N	2025-06-26	6	\N	\N	910000.00	JIR-2025-06
5	2025	\N	2025-07-25	7	\N	\N	980000.00	JIR-2025-07
6	2025	\N	2025-08-28	8	\N	\N	1020000.00	JIR-2025-08
7	2025	\N	2025-09-27	9	\N	\N	1050000.00	JIR-2025-09
8	2025	\N	2025-10-26	10	\N	\N	1100000.00	JIR-2025-10
9	2025	\N	2025-11-25	11	\N	\N	1080000.00	JIR-2025-11
10	2025	\N	2025-12-28	12	\N	\N	1120000.00	JIR-2025-12
11	2026	\N	2026-01-27	1	\N	\N	1150000.00	JIR-2026-01
12	2026	\N	2026-02-26	2	\N	\N	1180000.00	JIR-2026-02
13	2026	\N	2026-03-25	3	\N	\N	1200000.00	JIR-2026-03
14	2026	2026-04-20 06:39:39.327326	2026-04-20	4	\N	\N	400000.00	FACT-2026-05
\.


--
-- TOC entry 5109 (class 0 OID 24619)
-- Dependencies: 226
-- Data for Name: historique_actions; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.historique_actions (id, action, date_action, details, utilisateur_id, utilisateur_type) FROM stdin;
1	CREATION_FACTURE_JIRAMA	2026-04-20 06:39:39.375756	Création de la facture JIRAMA - Mois: 4/2026 - Numéro: FACT-2026-05 - Montant total: 400000	2	proprietaire
2	GENERATION_CHARGES	2026-04-20 06:39:49.438154	Génération des charges pour le mois 4/2026 - Total personnes: 20 - Total chambres: 10 - Montant eau/personne: 6666.67 - Montant élec/chambre: 26666.67	2	proprietaire
3	GENERATION_CHARGES	2026-04-20 06:39:49.448158	Génération des charges pour le mois 4/2026 - Total personnes: 20 - Total chambres: 10 - Montant eau/personne: 6666.67 - Montant élec/chambre: 26666.67	2	proprietaire
4	GENERATION_CHARGES	2026-04-20 06:39:49.471659	Génération des charges pour le mois 4/2026 - Total personnes: 20 - Total chambres: 10 - Montant eau/personne: 6666.67 - Montant élec/chambre: 26666.67	2	proprietaire
5	GENERATION_CHARGES	2026-04-20 06:39:49.479976	Génération des charges pour le mois 4/2026 - Total personnes: 20 - Total chambres: 10 - Montant eau/personne: 6666.67 - Montant élec/chambre: 26666.67	2	proprietaire
6	GENERATION_CHARGES	2026-04-20 06:39:49.495686	Génération des charges pour le mois 4/2026 - Total personnes: 20 - Total chambres: 10 - Montant eau/personne: 6666.67 - Montant élec/chambre: 26666.67	2	proprietaire
7	GENERATION_CHARGES	2026-04-20 06:39:49.504948	Génération des charges pour le mois 4/2026 - Total personnes: 20 - Total chambres: 10 - Montant eau/personne: 6666.67 - Montant élec/chambre: 26666.67	2	proprietaire
8	GENERATION_CHARGES	2026-04-20 06:39:49.525854	Génération des charges pour le mois 4/2026 - Total personnes: 20 - Total chambres: 10 - Montant eau/personne: 6666.67 - Montant élec/chambre: 26666.67	2	proprietaire
9	GENERATION_CHARGES	2026-04-20 06:39:49.529612	Génération des charges pour le mois 4/2026 - Total personnes: 20 - Total chambres: 10 - Montant eau/personne: 6666.67 - Montant élec/chambre: 26666.67	2	proprietaire
10	GENERATION_CHARGES	2026-04-20 06:39:49.543732	Génération des charges pour le mois 4/2026 - Total personnes: 20 - Total chambres: 10 - Montant eau/personne: 6666.67 - Montant élec/chambre: 26666.67	2	proprietaire
11	GENERATION_CHARGES	2026-04-20 06:39:49.559396	Génération des charges pour le mois 4/2026 - Total personnes: 20 - Total chambres: 10 - Montant eau/personne: 6666.67 - Montant élec/chambre: 26666.67	2	proprietaire
\.


--
-- TOC entry 5111 (class 0 OID 24632)
-- Dependencies: 228
-- Data for Name: locataire; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.locataire (id, adresse, date_creation, email, nom, prenom, telephone) FROM stdin;
1	Antananarivo	2025-01-15 08:00:00	hery.randria@email.com	RANDRIANARIVO	Hery	0321234501
2	Ivandry	2025-01-20 09:30:00	miora.rakoto@email.com	RAKOTOMALALA	Miora	0321234502
3	Ambohijatovo	2025-02-01 10:15:00	tovo.andria@email.com	ANDRIAMANANTENA	Tovo	0321234503
4	Andraharo	2025-02-10 11:00:00	lanto.razafy@email.com	RAZAFIMANDIMBY	Lanto	0321234504
5	Mahamasina	2025-03-01 14:20:00	nantenaina.rama@email.com	RAMAROSON	Nantenaina	0321234505
6	Ankorondrano	2025-03-15 15:45:00	faly.rakoto@email.com	RAKOTOARISOA	Faly	0321234506
7	67Ha	2025-04-01 08:30:00	soa.randria@email.com	RANDRIAMBOAVONJY	Soa	0321234507
8	Andohanilalana	2025-04-10 09:15:00	tahina.rajao@email.com	RAJAONARY	Tahina	0321234508
9	Ampefiloha	2025-05-01 10:00:00	toky.randria@email.com	RANDRIANASOLO	Toky	0321234509
10	Anosy	2025-05-15 11:30:00	haja.rakoto@email.com	RAKOTOVAO	Haja	0321234510
11	Antanimena	2025-06-01 13:45:00	nirina.andria@email.com	ANDRIANJAKA	Nirina	0321234511
12	Ankadifotsy	2025-06-10 14:20:00	lova.randria@email.com	RANDRIAMIARANA	Lova	0321234512
\.


--
-- TOC entry 5113 (class 0 OID 24642)
-- Dependencies: 230
-- Data for Name: logement; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.logement (id, capacite_max, created_at, description, loyer_base, numero, statut, type, updated_at) FROM stdin;
3	1	2025-01-01 00:00:00	Chambre simple, calme	150000.00	A103	Libre	Simple	2025-01-01 00:00:00
7	2	2025-01-01 00:00:00	Chambre confortable	250000.00	B203	Libre	Intermediaire	2025-01-01 00:00:00
11	4	2025-01-01 00:00:00	Suite luxe	400000.00	C303	Libre	VIP	2025-01-01 00:00:00
13	1	2025-01-01 00:00:00	Chambre économique	150000.00	D102	Libre	Simple	2025-01-01 00:00:00
15	2	2025-01-01 00:00:00	Chambre meublée	250000.00	E202	Libre	Intermediaire	2025-01-01 00:00:00
1	2	2025-01-01 00:00:00	Chambre simple, fenêtre sur cour	150000.00	A101	Occupé	Simple	2025-01-01 00:00:00
2	2	2025-01-01 00:00:00	Chambre simple avec balcon	150000.00	A102	Occupé	Simple	2025-01-01 00:00:00
5	3	2025-01-01 00:00:00	Chambre avec salon, climatisation	250000.00	B201	Occupé	Intermediaire	2025-01-01 00:00:00
6	3	2025-01-01 00:00:00	Chambre avec terrasse	250000.00	B202	Occupé	Intermediaire	2025-01-01 00:00:00
9	4	2025-01-01 00:00:00	Suite avec salon, cuisine, 2 chambres	400000.00	C301	Occupé	VIP	2025-01-01 00:00:00
10	4	2025-01-01 00:00:00	Suite prestige, vue panoramique	400000.00	C302	Occupé	VIP	2025-01-01 00:00:00
4	2	2025-01-01 00:00:00	Chambre simple, vue sur jardin	150000.00	A104	Occupé	Simple	2025-01-01 00:00:00
8	3	2025-01-01 00:00:00	Chambre familiale	250000.00	B204	Occupé	Intermediaire	2025-01-01 00:00:00
12	2	2025-01-01 00:00:00	Chambre rénovée	150000.00	D101	Occupé	Simple	2025-01-01 00:00:00
14	3	2025-01-01 00:00:00	Chambre avec bureau	250000.00	E201	Occupé	Intermediaire	2025-01-01 00:00:00
\.


--
-- TOC entry 5115 (class 0 OID 24658)
-- Dependencies: 232
-- Data for Name: notification; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.notification (id, date_creation, est_lu, message, type, contrat_id) FROM stdin;
1	2026-03-11 08:00:00	f	Rappel : Paiement de loyer de mars 2026 en retard	Paiement_rappel	2
2	2026-03-11 08:00:00	f	Rappel : Paiement de loyer de mars 2026 en retard	Paiement_rappel	3
3	2026-03-05 14:30:00	t	Paiement de mars 2026 confirmé	Paiement_confirmation	1
\.


--
-- TOC entry 5117 (class 0 OID 24671)
-- Dependencies: 234
-- Data for Name: paiement; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.paiement (id, annee, date_creation, date_paiement, mode_paiement, mois, montant, reference, statut, contrat_id) FROM stdin;
1	2025	\N	2025-04-05	Mobile_money	4	150000.00	PAY-2025-04-001	Payé	11
2	2025	\N	2025-05-03	Mobile_money	5	150000.00	PAY-2025-05-001	Payé	11
3	2025	\N	2025-06-07	Espèce	6	150000.00	\N	Payé	11
4	2025	\N	2025-04-10	Mobile_money	4	250000.00	PAY-2025-04-002	Payé	12
5	2025	\N	2025-05-12	Espèce	5	250000.00	\N	Payé	12
6	2025	\N	2025-06-15	Mobile_money	6	250000.00	PAY-2025-06-001	Payé	12
7	2026	\N	2026-01-05	Mobile_money	1	150000.00	PAY-2026-01-001	Payé	1
8	2026	\N	2026-02-03	Mobile_money	2	150000.00	PAY-2026-02-001	Payé	1
9	2026	\N	2026-03-05	Mobile_money	3	150000.00	PAY-2026-03-001	Payé	1
10	2026	\N	2026-01-08	Espèce	1	150000.00	\N	Payé	2
11	2026	\N	2026-02-07	Mobile_money	2	150000.00	PAY-2026-02-002	Payé	2
12	2026	\N	2026-03-10	Espèce	3	150000.00	\N	En_retard	2
13	2026	\N	2026-03-18	Mobile_money	3	250000.00	PAY-2026-03-002	En_retard	3
\.


--
-- TOC entry 5119 (class 0 OID 24687)
-- Dependencies: 236
-- Data for Name: proprietaire; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.proprietaire (id, date_inscription, email, mot_de_passe, nom, prenom, telephone) FROM stdin;
1	2026-03-23 13:37:08.683773	andry@cite.com	$2a$10$rjji546p.vxbDmBkuRy0Yu3JQfcK.0hxz9oVl.PqAXPWg.inkIsRK	Andry	Rakoto	0321234567
2	2026-03-23 15:59:29.081368	hervaisrfm@gmail.com	$2a$10$RauCiFjARUw1s.2qBA/SmuFdxnD8T27vsjvDFSdakmcePWL5YHJdG	Fanomezantoky	Hervais	0382144004
\.


--
-- TOC entry 5121 (class 0 OID 24699)
-- Dependencies: 238
-- Data for Name: recu_pdf; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.recu_pdf (id, chemin_fichier, date_envoi, date_generation, email_envoye, paiement_id) FROM stdin;
\.


--
-- TOC entry 5138 (class 0 OID 0)
-- Dependencies: 219
-- Name: charge_locataire_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.charge_locataire_id_seq', 13, true);


--
-- TOC entry 5139 (class 0 OID 0)
-- Dependencies: 221
-- Name: contrat_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.contrat_id_seq', 15, true);


--
-- TOC entry 5140 (class 0 OID 0)
-- Dependencies: 223
-- Name: facture_jirama_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.facture_jirama_id_seq', 14, true);


--
-- TOC entry 5141 (class 0 OID 0)
-- Dependencies: 225
-- Name: historique_actions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.historique_actions_id_seq', 11, true);


--
-- TOC entry 5142 (class 0 OID 0)
-- Dependencies: 227
-- Name: locataire_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.locataire_id_seq', 12, true);


--
-- TOC entry 5143 (class 0 OID 0)
-- Dependencies: 229
-- Name: logement_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.logement_id_seq', 15, true);


--
-- TOC entry 5144 (class 0 OID 0)
-- Dependencies: 231
-- Name: notification_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.notification_id_seq', 3, true);


--
-- TOC entry 5145 (class 0 OID 0)
-- Dependencies: 233
-- Name: paiement_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.paiement_id_seq', 13, true);


--
-- TOC entry 5146 (class 0 OID 0)
-- Dependencies: 235
-- Name: proprietaire_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.proprietaire_id_seq', 2, true);


--
-- TOC entry 5147 (class 0 OID 0)
-- Dependencies: 237
-- Name: recu_pdf_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.recu_pdf_id_seq', 1, false);


--
-- TOC entry 4919 (class 2606 OID 24589)
-- Name: charge_locataire charge_locataire_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.charge_locataire
    ADD CONSTRAINT charge_locataire_pkey PRIMARY KEY (id);


--
-- TOC entry 4921 (class 2606 OID 24605)
-- Name: contrat contrat_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.contrat
    ADD CONSTRAINT contrat_pkey PRIMARY KEY (id);


--
-- TOC entry 4923 (class 2606 OID 24617)
-- Name: facture_jirama facture_jirama_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.facture_jirama
    ADD CONSTRAINT facture_jirama_pkey PRIMARY KEY (id);


--
-- TOC entry 4927 (class 2606 OID 24630)
-- Name: historique_actions historique_actions_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.historique_actions
    ADD CONSTRAINT historique_actions_pkey PRIMARY KEY (id);


--
-- TOC entry 4929 (class 2606 OID 24640)
-- Name: locataire locataire_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.locataire
    ADD CONSTRAINT locataire_pkey PRIMARY KEY (id);


--
-- TOC entry 4933 (class 2606 OID 24656)
-- Name: logement logement_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.logement
    ADD CONSTRAINT logement_pkey PRIMARY KEY (id);


--
-- TOC entry 4937 (class 2606 OID 24669)
-- Name: notification notification_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.notification
    ADD CONSTRAINT notification_pkey PRIMARY KEY (id);


--
-- TOC entry 4939 (class 2606 OID 24685)
-- Name: paiement paiement_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.paiement
    ADD CONSTRAINT paiement_pkey PRIMARY KEY (id);


--
-- TOC entry 4941 (class 2606 OID 24697)
-- Name: proprietaire proprietaire_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proprietaire
    ADD CONSTRAINT proprietaire_pkey PRIMARY KEY (id);


--
-- TOC entry 4945 (class 2606 OID 24707)
-- Name: recu_pdf recu_pdf_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.recu_pdf
    ADD CONSTRAINT recu_pdf_pkey PRIMARY KEY (id);


--
-- TOC entry 4925 (class 2606 OID 24709)
-- Name: facture_jirama uk_458q1381vk136yf48ayhn7w5q; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.facture_jirama
    ADD CONSTRAINT uk_458q1381vk136yf48ayhn7w5q UNIQUE (numero_facture);


--
-- TOC entry 4943 (class 2606 OID 24715)
-- Name: proprietaire uk_86mfg4xubj9bq5d7yhf7s6hxh; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proprietaire
    ADD CONSTRAINT uk_86mfg4xubj9bq5d7yhf7s6hxh UNIQUE (email);


--
-- TOC entry 4931 (class 2606 OID 24711)
-- Name: locataire uk_8ctear1lkb99mgm07rks58r67; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.locataire
    ADD CONSTRAINT uk_8ctear1lkb99mgm07rks58r67 UNIQUE (email);


--
-- TOC entry 4947 (class 2606 OID 24717)
-- Name: recu_pdf uk_8oavfybd23wfny85l1ckumj6r; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.recu_pdf
    ADD CONSTRAINT uk_8oavfybd23wfny85l1ckumj6r UNIQUE (paiement_id);


--
-- TOC entry 4935 (class 2606 OID 24713)
-- Name: logement uk_e9b64v16m3enx132minovc5v9; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.logement
    ADD CONSTRAINT uk_e9b64v16m3enx132minovc5v9 UNIQUE (numero);


--
-- TOC entry 4954 (class 2620 OID 24758)
-- Name: contrat trigger_contrat_statut; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trigger_contrat_statut AFTER INSERT OR UPDATE ON public.contrat FOR EACH ROW EXECUTE FUNCTION public.update_logement_statut();


--
-- TOC entry 4952 (class 2606 OID 24738)
-- Name: paiement fk10c1k2kn8ywg4xtmhghiorrix; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.paiement
    ADD CONSTRAINT fk10c1k2kn8ywg4xtmhghiorrix FOREIGN KEY (contrat_id) REFERENCES public.contrat(id);


--
-- TOC entry 4953 (class 2606 OID 24743)
-- Name: recu_pdf fk1fwv3w1ha8i6kju3qhfwa1mi; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.recu_pdf
    ADD CONSTRAINT fk1fwv3w1ha8i6kju3qhfwa1mi FOREIGN KEY (paiement_id) REFERENCES public.paiement(id);


--
-- TOC entry 4949 (class 2606 OID 24728)
-- Name: contrat fkbg5h4wm69uup7y4st192a5717; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.contrat
    ADD CONSTRAINT fkbg5h4wm69uup7y4st192a5717 FOREIGN KEY (logement_id) REFERENCES public.logement(id);


--
-- TOC entry 4948 (class 2606 OID 24718)
-- Name: charge_locataire fkens7ve5y54jg8wnwiu4l9h4ad; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.charge_locataire
    ADD CONSTRAINT fkens7ve5y54jg8wnwiu4l9h4ad FOREIGN KEY (contrat_id) REFERENCES public.contrat(id);


--
-- TOC entry 4951 (class 2606 OID 24733)
-- Name: notification fkjp7ni9y2mcd25egpln3ly8kby; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.notification
    ADD CONSTRAINT fkjp7ni9y2mcd25egpln3ly8kby FOREIGN KEY (contrat_id) REFERENCES public.contrat(id);


--
-- TOC entry 4950 (class 2606 OID 24723)
-- Name: contrat fkp7hols6tlsatgb3ve32kbn5sv; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.contrat
    ADD CONSTRAINT fkp7hols6tlsatgb3ve32kbn5sv FOREIGN KEY (locataire_id) REFERENCES public.locataire(id);


-- Completed on 2026-04-20 07:08:52

--
-- PostgreSQL database dump complete
--

\unrestrict OsZQ6TAK7cB3NHivqdKZod5LTGNdj1UVHoFllwjBVOZCfytJFG84bvpflWHFxet

