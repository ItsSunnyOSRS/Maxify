package com.maxify;

import org.junit.Test;
import static org.junit.Assert.*;

public class NativeCapeIconsTest
{
    @Test public void copiesUnalteredPixelsIncludingTransparencyAndDetail()
    {
        int[] old = {0, 0x00333333, 0x00ffcc11, 0};
        int[] exact = {0x00000000, 0x00efcc22, 0x00997733, 0x00000001};
        int[] targetBefore = exact.clone();
        NativeCapeIcons.copyExact(old, exact);
        assertArrayEquals(exact, old);
        assertArrayEquals(targetBefore, exact);
    }

    @Test(expected = IllegalArgumentException.class)
    public void refusesMismatchedPixelCount()
    {
        NativeCapeIcons.copyExact(new int[10], new int[20]);
    }

    @Test public void requestPreservesEveryRenderingParameter()
    {
        NativeCapeIcons.Request original = new NativeCapeIcons.Request(100, 8, 1, 0x333333, 2);
        NativeCapeIcons.Request target = original.withId(200);
        assertEquals(new NativeCapeIcons.Request(200, 8, 1, 0x333333, 2), target);
        assertNotEquals(original, target);
        assertNotEquals(target, new NativeCapeIcons.Request(200, 8, 1, 0, 2));
        assertNotEquals(target, new NativeCapeIcons.Request(200, 1, 1, 0x333333, 2));
        assertNotEquals(target, new NativeCapeIcons.Request(200, 8, 2, 0x333333, 2));
        assertNotEquals(target, new NativeCapeIcons.Request(200, 8, 1, 0x333333, 0));
    }

    @Test public void restoresOnlyItsOwnPixelEdits()
    {
        int[] original = {1, 2, 3, 4};
        int[] target = {9, 8, 7, 6};
        NativeCapeIcons.Painted change = new NativeCapeIcons.Painted(original, target);
        assertTrue(change.apply(original));
        assertArrayEquals(target, original);
        change.restore(original);
        assertArrayEquals(new int[]{1, 2, 3, 4}, original);

        assertTrue(change.apply(original));
        original[0] = 99;
        change.restore(original);
        assertArrayEquals(new int[]{99, 8, 7, 6}, original);
    }

    @Test public void refusesToOverwriteUnexpectedSprite()
    {
        NativeCapeIcons.Painted change = new NativeCapeIcons.Painted(new int[]{1, 2}, new int[]{9, 8});
        int[] destination = {3, 4};
        assertFalse(change.apply(destination));
        assertArrayEquals(new int[]{3, 4}, destination);
    }
}
