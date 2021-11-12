package util;

import lang.User;
import org.junit.jupiter.api.Test;

public class UserUtilTest {

    @Test
    void getTotalXpAmountTest() {

        User user = new User();
        user.setLevel(0);
        user.setXpAmount(10);
        System.out.println(UserUtil.getTotalXpAmount(user));

    }

    @Test
    void mathModTest() {

        System.out.println(20%5);

    }
}
