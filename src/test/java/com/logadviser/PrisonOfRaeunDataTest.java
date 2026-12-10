package com.logadviser;

import com.google.gson.Gson;
import com.logadviser.data.StaticData;
import com.logadviser.data.StaticDataLoader;
import com.logadviser.engine.AdviserEngine;
import com.logadviser.engine.RankedActivity;
import java.util.Arrays;
import java.util.HashSet;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Pins the data for running laps of the Prison of Ræun agility course (activity 265, gated on
 * The Graveyard).
 * <p>
 * Values follow the source spreadsheet (9 Dec 2026 update): 33 laps per hour on the faster
 * version of the course. Sunken treasure is a guaranteed exact drop and Ghostly sail fabric a
 * guaranteed exact-and-independent one, so each takes one lap. The Fremennik graceful ornament kit
 * (1/36), Fremennik sail fabric (1/200) and the Giant squirrel (1/5175) share the combining bucket.
 */
public class PrisonOfRaeunDataTest
{
	private static final int PRISON_OF_RAEUN = 265;
	private static final int SUNKEN_TREASURE = 35033;
	private static final int GHOSTLY_SAIL_FABRIC = 35031;
	private static final int FREMENNIK_GRACEFUL_KIT = 35027;
	private static final int FREMENNIK_SAIL_FABRIC = 35029;
	private static final int GIANT_SQUIRREL = 20659;
	private static final double LAPS_PER_HOUR = 33.0;

	private StaticData data;
	private AdviserEngine engine;

	@Before
	public void setUp() throws Exception
	{
		data = StaticDataLoader.loadAll(new Gson());
		engine = new AdviserEngine(data, () -> false);
		engine.setIgnoreRequirements(true);
	}

	@Test
	public void aGuaranteedSlotTakesOneLap()
	{
		RankedActivity r = find();
		assertEquals(1.0 / LAPS_PER_HOUR, r.getTimeToNextSlotHours(), 1e-9);
		assertEquals("the activity covers five slots", 5, r.getSlotsTotal());
	}

	@Test
	public void secondGuaranteedSlotStillTakesOneLap()
	{
		engine.markObtained(SUNKEN_TREASURE);
		RankedActivity r = find();
		assertEquals(1.0 / LAPS_PER_HOUR, r.getTimeToNextSlotHours(), 1e-9);
		assertEquals(GHOSTLY_SAIL_FABRIC, r.getDisplayItem().getItemId());
	}

	@Test
	public void kitSailFabricAndSquirrelCombine()
	{
		engine.markObtained(SUNKEN_TREASURE);
		engine.markObtained(GHOSTLY_SAIL_FABRIC);
		double combined = 1.0 / (1.0 / 36.0 + 1.0 / 200.0 + 1.0 / 5175.0);
		RankedActivity r = find();
		assertEquals(combined / LAPS_PER_HOUR, r.getTimeToNextSlotHours(), 1e-9);
		assertEquals(FREMENNIK_GRACEFUL_KIT, r.getDisplayItem().getItemId());
	}

	@Test
	public void sailFabricAndSquirrelRemainAfterTheKit()
	{
		engine.markObtained(SUNKEN_TREASURE);
		engine.markObtained(GHOSTLY_SAIL_FABRIC);
		engine.markObtained(FREMENNIK_GRACEFUL_KIT);
		double combined = 1.0 / (1.0 / 200.0 + 1.0 / 5175.0);
		assertEquals(combined / LAPS_PER_HOUR, find().getTimeToNextSlotHours(), 1e-9);
	}

	@Test
	public void newSlotNamesResolveFromTheClogChatString()
	{
		for (int id : new HashSet<>(Arrays.asList(SUNKEN_TREASURE, GHOSTLY_SAIL_FABRIC,
			FREMENNIK_GRACEFUL_KIT, FREMENNIK_SAIL_FABRIC, GIANT_SQUIRREL)))
		{
			String name = data.slotsByItemId().get(id).getSlotName().toLowerCase();
			assertEquals(Integer.valueOf(id), data.itemIdsByName().get(name));
		}
	}

	private RankedActivity find()
	{
		for (RankedActivity r : engine.getRanking())
		{
			if (r.getActivity().getIndex() == PRISON_OF_RAEUN)
			{
				return r;
			}
		}
		throw new AssertionError("Prison of Ræun not in ranking");
	}
}
