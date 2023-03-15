package util;

import lang.User;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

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

        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("option_492", 2);

        for(int i = 1; i <= map.size(); i++) {
            System.out.println(i);
        }

    }
}
