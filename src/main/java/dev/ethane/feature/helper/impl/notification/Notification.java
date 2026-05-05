package dev.ethane.feature.helper.impl.notification;

import dev.ethane.utils.render.animation.Animation;
import dev.ethane.utils.render.animation.Easing;

public class Notification {
   public final String title;
   public final String description;
   public final long expiration;
   public float width;
   public final Animation xAnimation = new Animation(Easing.OUT_QUART, 400L);
   public final Animation yAnimation = new Animation(Easing.OUT_QUART, 400L);

   public Notification(String title, String description, long expiration) {
      this.title = title;
      this.description = description;
      this.expiration = System.currentTimeMillis() + expiration;
   }
}
