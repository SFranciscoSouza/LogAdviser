package com.logadviser;

import com.google.gson.Gson;
import com.logadviser.data.ActivityItem;
import com.logadviser.data.StaticData;
import com.logadviser.data.StaticDataLoader;
import com.logadviser.engine.AdviserEngine;
import com.logadviser.engine.RankedActivity;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Pins the deep sea trawling rates and the Giant squirrel changes from the source spreadsheet's
 * v1.4.2.1 update.
 * <p>
 * Trawling is counted in fishing attempts (one every 3 ticks, 2000 per hour) because each drop rolls
 * on something different: Soup on every attempt, Angler's paint on the player's own catches, and the
 * rare fish on catches by the player or a crewmate (4% of 1200 attempts per hour, or 0.024 catches
 * per player attempt).
 */
public class DeepSeaTrawlingDataTest
{
	private static final double ATTEMPTS_PER_HOUR = 2000.0;
	private static final double CREWMATE_CATCHES = 0.024;

	private static final int SOUP = 31283;
	private static final int ANGLERS_PAINT = 32096;
	private static final int GIANT_SQUIRREL = 20659;
	private static final int GRACEFUL_HOOD = 30045;
	private static final int GRACEFUL_TOP = 30051;

	private static final int HALLOWED_COFFIN = 86;
	private static final int COLOSSAL_WYRM = 117;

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
	public void eachShoalUsesItsOwnCatchChance()
	{
		assertShoal(220, 31408, 0.1211, 2000.0);
		assertShoal(221, 31412, 0.1133, 2000.0);
		assertShoal(222, 31416, 0.1094, 4000.0);
		assertShoal(223, 31420, 0.1016, 4000.0);
		assertShoal(224, 31424, 0.0938, 6000.0);
		assertShoal(225, 31428, 0.0820, 6000.0);
	}

	@Test
	public void giantSquirrelRates()
	{
		assertEquals(2000.0, rate(HALLOWED_COFFIN, GIANT_SQUIRREL), 1e-9);
		assertEquals(69184.0, rate(COLOSSAL_WYRM, GIANT_SQUIRREL), 1e-9);
		long sources = data.getActivityItems().stream()
			.filter(i -> i.getItemId() == GIANT_SQUIRREL).count();
		assertEquals(sources, data.slotsByItemId().get(GIANT_SQUIRREL).getActivityCount());
	}

	@Test
	public void gracefulPiecesFollowTheHood()
	{
		engine.markObtained(GRACEFUL_HOOD);
		RankedActivity r = find(COLOSSAL_WYRM);
		assertEquals(1.0 / 235.0, r.getTimeToNextSlotHours(), 1e-9);
		assertEquals(GRACEFUL_TOP, r.getDisplayItem().getItemId());
	}

	private void assertShoal(int activity, int rareFish, double catchChance, double rareFishRate)
	{
		double paint = 18000.0 / catchChance;
		double fish = rareFishRate / (catchChance + CREWMATE_CATCHES);
		assertEquals(360000.0, rate(activity, SOUP), 1e-9);
		assertEquals(paint, rate(activity, ANGLERS_PAINT), 0.001);
		assertEquals(fish, rate(activity, rareFish), 0.001);

		double combined = 1.0 / (1.0 / 360000.0 + 1.0 / paint + 1.0 / fish);
		assertEquals(combined / ATTEMPTS_PER_HOUR, find(activity).getTimeToNextSlotHours(), 1e-6);
	}

	private double rate(int activity, int itemId)
	{
		for (ActivityItem i : data.getActivityItems())
		{
			if (i.getActivityIndex() == activity && i.getItemId() == itemId)
			{
				return i.getDropRateAttempts();
			}
		}
		throw new AssertionError("no row for item " + itemId + " in activity " + activity);
	}

	private RankedActivity find(int activity)
	{
		for (RankedActivity r : engine.getRanking())
		{
			if (r.getActivity().getIndex() == activity)
			{
				return r;
			}
		}
		throw new AssertionError("activity " + activity + " not in ranking");
	}
}
