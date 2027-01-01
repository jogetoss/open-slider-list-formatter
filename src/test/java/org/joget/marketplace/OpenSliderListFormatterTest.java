package org.joget.marketplace;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class OpenSliderListFormatterTest {

    @Test
    public void escapesSliderMarkupAsAJsonString() {
        assertEquals("\"\\u003cdiv a=\\\"1\\\">x\\\\y\\n\\u003c/div>\"",
                OpenSliderListFormatter.jsonString("<div a=\"1\">x\\y\n</div>"));
    }

    @Test
    public void holderCannotBeClosedEarlyByTheMarkup() {
        String holder = OpenSliderListFormatter.topSliderHolder("t1", "<script>var a = 1;</script><!-- c -->");
        assertTrue(holder.startsWith("<script type=\"application/json\" id=\"t1\">"));
        //the only "</script" is the holder's own closing tag
        assertEquals(holder.indexOf("</script"), holder.lastIndexOf("</script"));
        assertTrue(holder.endsWith("</script>"));
    }

    @Test
    public void titleCannotEndTheClickScript() {
        for (String title : new String[]{"27\" monitor", "it's", "a\\'+alert(1)+\\'", "x\" onmouseover=\"alert(1)", "&#39;+alert(1)+&#39;", "a\nb"}) {
            String text = OpenSliderListFormatter.onClickText(title);
            assertTrue(title, text.matches("(\\\\u[0-9a-f]{4}|[^'\"\\\\<>&\\n])*"));
        }
        assertEquals("27\\u0022 monitor", OpenSliderListFormatter.onClickText("27\" monitor"));
        assertEquals("Design the rocket", OpenSliderListFormatter.onClickText("Design the rocket"));
    }

    @Test
    public void tabNameIsPlainText() {
        assertEquals("Design  rocket", OpenSliderListFormatter.plainText("Design <img src=x onerror=\"alert(1)\"> rocket"));
        assertEquals("R&D: 5 < 6", OpenSliderListFormatter.plainText("R&D: 5 < 6"));
    }
}
