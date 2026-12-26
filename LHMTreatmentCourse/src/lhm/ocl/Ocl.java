package lhm.ocl;

/**
 * Checks OCL constraints at run time. Java has no OCL of its own, so each
 * constraint in OCL.md is written as a call to inv(), pre() or post().
 */
public final class Ocl {

    private Ocl() {
    }

    /** Invariant: must always be true for the object. */
    public static void inv(String context, String rule, boolean holds, String detail) {
        check("inv", context, rule, holds, detail);
    }

    /** Precondition: must be true before the operation changes anything. */
    public static void pre(String context, String rule, boolean holds, String detail) {
        check("pre", context, rule, holds, detail);
    }

    /** Postcondition: must be true when the operation has finished. */
    public static void post(String context, String rule, boolean holds, String detail) {
        check("post", context, rule, holds, detail);
    }

    private static void check(String kind, String context, String rule, boolean holds, String detail) {
        if (!holds) {
            throw new OclViolationException(kind, context, rule, detail);
        }
    }
}
