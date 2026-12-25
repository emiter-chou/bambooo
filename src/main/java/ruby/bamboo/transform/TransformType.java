package ruby.bamboo.transform;

public enum TransformType {
    NONE("none"),
    SQUID("squid"),
    BAT("bat"),
    FOX("fox"),
    DOLPHIN("dolphin");

    public final String id;

    TransformType(String id) {
        this.id = id;
    }

    public static TransformType byId(String id) {
        for (TransformType t : values()) {
            if (t.id.equals(id)) {
                return t;
            }
        }
        return NONE;
    }
}
