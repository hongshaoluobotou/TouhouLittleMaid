package com.github.tartaricacid.touhoulittlemaid.client.resource.listener;

import net.minecraft.resources.Identifier;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class EmojiResourceTest {
    @Test
    public void oversizedFilenameDimensionsDoNotAbortResourceReload() {
        var resource = EmojiReloadListener.EmojiResource.parse(Identifier.parse("test:emoji-999999999999999999999x1.png"));
        assertEquals(256, resource.width());
        assertEquals(8, resource.height());
    }
}
