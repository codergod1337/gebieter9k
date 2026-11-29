package de.gebiter.knowledge.model;

/**
 * Die Art einer Wissensseite, Feld {@code pageKind} im Kern {@code KNOWLEDGE} (Nutzer 2026-11-29: „die übungsseiten
 * bitte einheitlich mit einem eigenen symbol kennzeichnen, dass man sofort sieht ob es sich um eine theorie seite oder
 * übungsseite handelt“). Die Art steht als eigenes Feld im Dokument; sie wird nie aus dem Titel oder aus Schlagwörtern
 * erraten. Jede Art hat in der Oberfläche ihr Symbol. Eine weitere Art ist ein weiterer Wert hier und ein Eintrag in
 * {@code knowledgePageKinds.ts} im Frontend.
 */
public enum KnowledgePageKind {
	/** Theorie: erklärt ein Thema. Das gilt auch für jede Seite, die das Feld nicht trägt. */
	THEORY,
	/** Übung: Aufgaben mit Ansatz und Lösung. */
	EXERCISE
}
