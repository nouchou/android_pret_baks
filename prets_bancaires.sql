-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1
-- Généré le : sam. 14 juin 2025 à 16:17
-- Version du serveur : 10.4.32-MariaDB
-- Version de PHP : 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `prets_bancaires`
--

-- --------------------------------------------------------

--
-- Structure de la table `pret_bancaire`
--

CREATE TABLE `pret_bancaire` (
  `numero_compte` varchar(20) NOT NULL,
  `nom_client` varchar(100) NOT NULL,
  `nom_banque` varchar(100) NOT NULL,
  `montant` decimal(15,2) NOT NULL,
  `date_pret` date NOT NULL,
  `taux_pret` decimal(5,4) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `pret_bancaire`
--

INSERT INTO `pret_bancaire` (`numero_compte`, `nom_client`, `nom_banque`, `montant`, `date_pret`, `taux_pret`) VALUES
('12356', 'lalaina', 'nac', 500000.00, '2025-06-14', 5.0000),
('17293)', 'Ford', 'BFG', 50000.00, '2025-06-20', 5.0000),
('276531h-f', 'Nosoavina Patrick', 'BNU', 1500000.00, '2015-03-25', 4.0000),
('7383)3)', 'ANDRIAMIANDRISOA', 'BFG', 25083.00, '2025-05-14', 5.0000);

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `pret_bancaire`
--
ALTER TABLE `pret_bancaire`
  ADD PRIMARY KEY (`numero_compte`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
