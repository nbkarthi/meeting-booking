package algebraic;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SanityTestTest {

     @Test
     @DisplayName("Test sorting an array of ints")
    public void test() {
        SanityTest app = new SanityTest();
        int[] input = new int[]{3, 2, 1,10,7,6,8,5};
        app.sort(input);
        assertArrayEquals(new int[]{1,2,3,5,6,7,8,10}, input);
        assertEquals(true,true);
        assertTrue(true);
    }

}