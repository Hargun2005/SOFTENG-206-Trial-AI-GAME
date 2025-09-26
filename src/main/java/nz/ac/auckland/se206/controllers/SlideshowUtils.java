package nz.ac.auckland.se206.controllers;

import javafx.scene.image.ImageView;

public final class SlideshowUtils {

  private SlideshowUtils() {}

  public static int setSlideVisible(
      ImageView slide1, ImageView slide2, ImageView slide3, int slideNumber) {
    slide1.setVisible(slideNumber == 1);
    slide2.setVisible(slideNumber == 2);
    slide3.setVisible(slideNumber == 3);
    return slideNumber;
  }
}
