package com.logadviser.ui;

import java.util.Collection;
import java.util.Locale;

/** Text matching for the sidebar search bar. */
final class ActivitySearch
{
	private ActivitySearch()
	{
	}

	/** Lowercases, drops apostrophes ("kril" finds "K'ril") and turns other punctuation into spaces. */
	static String normalize(String s)
	{
		if (s == null)
		{
			return "";
		}
		return s.toLowerCase(Locale.ROOT)
			.replaceAll("['\u2019]", "")
			.replaceAll("[^a-z0-9]+", " ")
			.trim();
	}

	/** The boss name an NPC hint opens with ("Kree'arra — Armadyl GWD." gives "Kree'arra"), without the
	 *  location text after the dash. Empty when the hint has no such prefix. */
	static String bossName(String hint)
	{
		int dash = hint == null ? -1 : hint.indexOf(" \u2014 ");
		return dash < 0 ? "" : hint.substring(0, dash);
	}

	/** True if a single term contains every word of the query. Both the query and the terms must
	 *  already be normalized. An empty query matches everything. */
	static boolean matches(String query, Collection<String> terms)
	{
		if (query.isEmpty())
		{
			return true;
		}
		String[] words = query.split(" ");
		for (String term : terms)
		{
			boolean all = true;
			for (String word : words)
			{
				if (!term.contains(word))
				{
					all = false;
					break;
				}
			}
			if (all)
			{
				return true;
			}
		}
		return false;
	}
}
