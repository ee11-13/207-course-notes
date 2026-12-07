/**
 * A rectangle with a width and a height that can be scaled and compared by area.
 */
public class Rectangle {
  private double width;
  private double height;

  /**
   * Creates a rectangle with the given dimensions.
   *
   * @param width the initial width
   * @param height the initial height
   */
  public Rectangle(double width, double height) {
    this.width = width;
    this.height = height;
  }

  /**
   * Returns the product of the width and height.
   *
   * @return this rectangle's area
   */
  public double area() {
    return width * height;
  }

  /**
   * Multiplies both dimensions by the given factor.
   *
   * @param factor the multiplier applied to each dimension
   */
  public void scale(double factor) {
    width = width * factor;
    height = height * factor;
  }

  /**
   * Returns whether this rectangle has a larger area than the other rectangle.
   *
   * @param other the rectangle to compare with
   * @return true if this rectangle's area is strictly greater
   */
  public boolean isLargerThan(Rectangle other) {
    return area() > other.area();
  }
}
