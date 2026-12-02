package de.gebiter.knowledge;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Liest aus dem Inhalt einer Wissensseite (Feld {@code content}, ein JSON-Text, Format in {@code docu/blockcontent.md})
 * das Wenige, das das Backend selbst wissen muss: die GUIDs ihrer Gleichungen und den Text für die Suche. Mit den GUIDs
 * im eigenen Feld des Solr-Dokuments lässt sich zu einer Gleichung serverweit ihre Seite auflösen (Nutzer 2026-11-27:
 * „wenn ich eine gleichung habe, kann ich die seite mit der gleichungsguid auflösen und dann direkt zu der jeweiligen
 * gleichung springen“). Der Text für die Suche (Feld {@code searchText}, seit 2026-12-02) ist alles, was man auf der
 * Seite liest, ohne Formeln, Verweise auf Gleichungen und Auszeichnungen.
 * <p>
 * Wie die Stücke im JSON heißen, steht in der {@code application.yaml} ({@code gebiter.knowledge.content.*}); alles
 * andere am Inhalt liest und prüft weiter nur das Frontend.
 */
@Component
public class KnowledgeContentReader {

	private final ObjectMapper objectMapper;

	/** Unter diesem Namen steht in einem Inhalt und in einem Element die Liste seiner Elemente. */
	private final String elementsKey;

	/** Unter diesem Namen steht an einem Element seine Art. */
	private final String typeKey;

	/** Unter diesem Namen steht an einem Element seine feste Kennung. */
	private final String guidKey;

	/** So heißt die Art einer Gleichung. */
	private final String equationType;

	/** Unter diesem Namen steht der Titel einer ContentBox oder eines Aufklappers. */
	private final String titleKey;

	/** Unter diesem Namen steht der Text eines Absatzes, einer Überschrift oder eines Hinweises. */
	private final String textKey;

	/** Unter diesem Namen stehen die Punkte einer Liste. */
	private final String itemsKey;

	/** Eine Formel zwischen Dollarzeichen; für die Suche steht an ihrer Stelle {@link #formulaReplacement}. */
	private final Pattern inlineFormulaPattern;

	/** Was im Text für die Suche an der Stelle einer Formel steht. */
	private final String formulaReplacement;

	/** Ein Verweis auf eine Gleichung; fällt für die Suche weg. */
	private final Pattern equationReferencePattern;

	/** Die Zeichen für Fettdruck; fallen für die Suche weg. */
	private final Pattern boldPattern;

	/** Ein Link; für die Suche bleibt sein Text (Gruppe 1). */
	private final Pattern linkPattern;

	public KnowledgeContentReader(ObjectMapper objectMapper,
			@Value("${gebiter.knowledge.content.elements-key}") String elementsKey,
			@Value("${gebiter.knowledge.content.type-key}") String typeKey,
			@Value("${gebiter.knowledge.content.guid-key}") String guidKey,
			@Value("${gebiter.knowledge.content.equation-type}") String equationType,
			@Value("${gebiter.knowledge.content.title-key}") String titleKey,
			@Value("${gebiter.knowledge.content.text-key}") String textKey,
			@Value("${gebiter.knowledge.content.items-key}") String itemsKey,
			@Value("${gebiter.knowledge.content.inline-formula-pattern}") String inlineFormulaRegex,
			@Value("${gebiter.knowledge.content.formula-replacement}") String formulaReplacement,
			@Value("${gebiter.knowledge.content.equation-reference-pattern}") String equationReferenceRegex,
			@Value("${gebiter.knowledge.content.bold-pattern}") String boldRegex,
			@Value("${gebiter.knowledge.content.link-pattern}") String linkRegex) {
		this.objectMapper = objectMapper;
		this.elementsKey = elementsKey;
		this.typeKey = typeKey;
		this.guidKey = guidKey;
		this.equationType = equationType;
		this.titleKey = titleKey;
		this.textKey = textKey;
		this.itemsKey = itemsKey;
		this.inlineFormulaPattern = Pattern.compile(inlineFormulaRegex);
		this.formulaReplacement = formulaReplacement;
		this.equationReferencePattern = Pattern.compile(equationReferenceRegex);
		this.boldPattern = Pattern.compile(boldRegex);
		this.linkPattern = Pattern.compile(linkRegex);
	}

	/**
	 * Die GUIDs aller Gleichungen eines Inhalts in seiner Reihenfolge, jede einmal, auch die in ContentBoxen und
	 * Aufklappern. Eine Kennung, die keine GUID ist, zählt nicht. Lässt sich der Inhalt nicht als JSON lesen, kommt eine
	 * leere Liste: Ob der Inhalt gültig ist, prüft der Aufrufer vorher.
	 */
	public List<String> readEquationGuids(String content) {
		List<String> equationGuids = new ArrayList<>();
		if (content == null) {
			return equationGuids;
		}
		JsonNode contentJson;
		try {
			contentJson = objectMapper.readTree(content);
		} catch (JacksonException jacksonException) {
			return equationGuids;
		}
		if (contentJson == null) {
			return equationGuids;
		}
		JsonNode elementsJson = contentJson.get(elementsKey);
		collectEquationGuids(elementsJson, equationGuids);
		return equationGuids;
	}

	/** Sammelt die GUIDs der Gleichungen einer Liste von Elementen und, wo ein Element selbst Elemente enthält, auch dort. */
	private void collectEquationGuids(JsonNode elementsJson, List<String> equationGuids) {
		boolean isList = elementsJson != null && elementsJson.isArray();
		if (!isList) {
			return;
		}
		for (JsonNode elementJson : elementsJson) {
			boolean isObject = elementJson != null && elementJson.isObject();
			if (!isObject) {
				continue;
			}
			String elementType = readText(elementJson, typeKey);
			boolean isEquation = equationType.equals(elementType);
			if (isEquation) {
				String equationGuid = readText(elementJson, guidKey);
				boolean validGuid = isGuid(equationGuid);
				boolean alreadyCollected = equationGuids.contains(equationGuid);
				if (validGuid && !alreadyCollected) {
					equationGuids.add(equationGuid);
				}
			}
			JsonNode nestedElementsJson = elementJson.get(elementsKey);
			collectEquationGuids(nestedElementsJson, equationGuids);
		}
	}

	/**
	 * Der Text eines Inhalts für die Suche: Titel, Texte und Listenpunkte aller Elemente in ihrer Reihenfolge, auch in
	 * ContentBoxen und Aufklappern, je Stück eine Zeile; ohne Formeln, Verweise auf Gleichungen und Fettdruck, Links nur
	 * mit ihrem Text. Gleichungen und Figuren tragen nichts bei. Lässt sich der Inhalt nicht als JSON lesen, kommt ein
	 * leerer Text.
	 */
	public String readSearchText(String content) {
		List<String> textPieces = new ArrayList<>();
		if (content == null) {
			return "";
		}
		JsonNode contentJson;
		try {
			contentJson = objectMapper.readTree(content);
		} catch (JacksonException jacksonException) {
			return "";
		}
		if (contentJson == null) {
			return "";
		}
		JsonNode elementsJson = contentJson.get(elementsKey);
		collectTextPieces(elementsJson, textPieces);
		return String.join("\n", textPieces);
	}

	/** Sammelt die Texte einer Liste von Elementen und, wo ein Element selbst Elemente enthält, auch dort. */
	private void collectTextPieces(JsonNode elementsJson, List<String> textPieces) {
		boolean isList = elementsJson != null && elementsJson.isArray();
		if (!isList) {
			return;
		}
		for (JsonNode elementJson : elementsJson) {
			boolean isObject = elementJson != null && elementJson.isObject();
			if (!isObject) {
				continue;
			}
			String elementType = readText(elementJson, typeKey);
			boolean isEquation = equationType.equals(elementType);
			if (!isEquation) {
				String title = readText(elementJson, titleKey);
				addCleanText(title, textPieces);
				String text = readText(elementJson, textKey);
				addCleanText(text, textPieces);
				JsonNode itemsJson = elementJson.get(itemsKey);
				boolean hasItems = itemsJson != null && itemsJson.isArray();
				if (hasItems) {
					for (JsonNode itemJson : itemsJson) {
						boolean isText = itemJson != null && itemJson.isString();
						if (isText) {
							String item = itemJson.stringValue();
							addCleanText(item, textPieces);
						}
					}
				}
			}
			JsonNode nestedElementsJson = elementJson.get(elementsKey);
			collectTextPieces(nestedElementsJson, textPieces);
		}
	}

	/** Nimmt einen Text auf: Formeln werden zu einem Platzhalter, Verweise auf Gleichungen und Fettdruck fallen weg, Links bleiben mit ihrem Text; leer: nichts. */
	private void addCleanText(String rawText, List<String> textPieces) {
		if (rawText == null) {
			return;
		}
		Matcher inlineFormulaMatcher = inlineFormulaPattern.matcher(rawText);
		String quotedFormulaReplacement = Matcher.quoteReplacement(formulaReplacement);
		String withoutFormulas = inlineFormulaMatcher.replaceAll(quotedFormulaReplacement);
		Matcher equationReferenceMatcher = equationReferencePattern.matcher(withoutFormulas);
		String withoutEquationReferences = equationReferenceMatcher.replaceAll(" ");
		Matcher linkMatcher = linkPattern.matcher(withoutEquationReferences);
		// "$1" ist Javas Schreibweise für „der Text der ersten Gruppe“ (der Linktext)
		String withLinkTexts = linkMatcher.replaceAll("$1");
		Matcher boldMatcher = boldPattern.matcher(withLinkTexts);
		String withoutBold = boldMatcher.replaceAll("");
		String cleanText = withoutBold.strip();
		if (!cleanText.isEmpty()) {
			textPieces.add(cleanText);
		}
	}

	/** Der Text unter diesem Namen an einem Element; {@code null}, wenn dort keiner steht. */
	private String readText(JsonNode elementJson, String key) {
		JsonNode valueJson = elementJson.get(key);
		boolean isText = valueJson != null && valueJson.isString();
		if (!isText) {
			return null;
		}
		return valueJson.stringValue();
	}

	private boolean isGuid(String text) {
		if (text == null) {
			return false;
		}
		try {
			UUID.fromString(text);
			return true;
		} catch (IllegalArgumentException illegalArgumentException) {
			return false;
		}
	}
}
