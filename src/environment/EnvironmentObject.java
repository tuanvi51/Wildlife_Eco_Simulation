package environment;

import geometry.*;

public abstract class EnvironmentObject {
	protected String id;
	protected Vector2 position;
	protected PolygonShape shape;
	protected boolean blocksMovement;
	
	protected EnvironmentObject(String id, Vector2 position, PolygonShape shape, boolean blocksMovement) {
	    if (id == null) throw new IllegalArgumentException("Id must not be null");
	    if (position == null) throw new IllegalArgumentException("Position must not be null");
	    if (shape == null) throw new IllegalArgumentException("Shape must not be null");

	    this.id = id;
	    this.position = position;
	    this.shape = shape;
	    this.blocksMovement = blocksMovement;
	}
	
	public String getId() {
		return id;
	}
	
	public Vector2 getPosition() {
		return position;
	}
	
	public PolygonShape getShape() {
		return shape;
	}
	
	public boolean blocksMovement() {
		return blocksMovement;
	}
	
	public boolean contains(Vector2 point) {
		if (point == null || shape == null) return false;
		return shape.contains(point);
    }
	
}
