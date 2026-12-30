package com.logadviser.ui;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ActivitySearchTest
{
	private static final List<String> KREE = terms(
		"Killing kree'arra", ActivitySearch.bossName("Kree'arra \u2014 Armadyl GWD."),
		"Armadyl helmet", "Pet kree'arra", "Godsword shard 1");

	private static List<String> terms(String... raw)
	{
		return Stream.of(raw).map(ActivitySearch::normalize).collect(Collectors.toList());
	}

	private static boolean find(String query, List<String> terms)
	{
		return ActivitySearch.matches(ActivitySearch.normalize(query), terms);
	}

	@Test
	public void everyTypedPrefixKeepsMatching()
	{
		String full = "Armadyl helmet";
		for (int i = 0; i <= full.length(); i++)
		{
			assertTrue(full.substring(0, i), find(full.substring(0, i), KREE));
		}
	}

	@Test
	public void ignoresCaseAndPunctuation()
	{
		for (String q : Arrays.asList("KREE'ARRA", "kreearra", "kree arra", "kree\u2019arra", "  kree  "))
		{
			assertTrue(q, find(q, KREE));
		}
	}

	@Test
	public void allWordsMustMatchTheSameName()
	{
		assertTrue(find("shard godsword", KREE));
		assertFalse(find("helmet shard", KREE));
		assertFalse(find("zulrah", KREE));
		assertFalse(find("a", Collections.emptyList()));
	}

	@Test
	public void bossNameDropsLocation()
	{
		assertEquals("Dagannoth Kings",
			ActivitySearch.bossName("Dagannoth Kings \u2014 Waterbirth Island dungeon, third floor."));
		assertEquals("", ActivitySearch.bossName("No prefix here"));
		assertEquals("", ActivitySearch.bossName(""));
	}
}
