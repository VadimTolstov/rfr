package io.student.rangiffler.utils;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class RandomDataUtils {
  private RandomDataUtils() {
  }

  public static String randomUsername() {
    return "rfr_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
  }

  public static String randomPassword() {
    return "Pass" + UUID.randomUUID().toString().replace("-", "").substring(0, 6) + "!";
  }

  public static String randomFirstName() {
    return "First" + randomSuffix(8);
  }

  public static String randomSurname() {
    return "Surname" + randomSuffix(8);
  }

  public static int randomLikeCount() {
    int likes;
    do {
      likes = ThreadLocalRandom.current().nextInt(11, 9973);
    } while (likes % 10 == 0);
    return likes;
  }

  private static String randomSuffix(int length) {
    return UUID.randomUUID().toString().replace("-", "").substring(0, length);
  }
}
