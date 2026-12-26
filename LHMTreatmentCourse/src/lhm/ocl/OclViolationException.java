package lhm.ocl;

/**
 * Thrown when an OCL constraint is false. It carries the kind (inv, pre or
 * post), the context and the rule name, so an error points back to OCL.md.
 */
public class OclViolationException extends IllegalStateException {
    private final String kind;
    private final String context;
    private final String rule;

    public OclViolationException(String kind, String context, String rule, String detail) {
        super(kind + " " + rule + " violated in " + context + ": " + detail);
        this.kind = kind;
        this.context = context;
        this.rule = rule;
    }

    public String getKind() {
        return kind;
    }

    public String getContext() {
        return context;
    }

    public String getRule() {
        return rule;
    }
}
