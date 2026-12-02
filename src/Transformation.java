import soot.*;
import soot.jimple.*;
import java.util.*;



public class Transformation extends BodyTransformer {

    private static int castCounter = 0;
    public static int totalDevirtualizedCalls = 0;
    @Override
    public void internalTransform(Body body, String phaseName, Map<String, String> options) {

        Map<Unit, SootMethod> monoTargets = AnalysisTransformer.monoTargets;
        Map<SootMethod, SootMethod> wrapperCache = AnalysisTransformer.wrapperCache;

        if (monoTargets.isEmpty()) return;

        PatchingChain<Unit> units = body.getUnits();
        List<Unit> toProcess = new ArrayList<>(units);
        int devirtualizedCount = 0;

        for (Unit unit : toProcess) {
            if (!(unit instanceof Stmt)) continue;
            Stmt stmt = (Stmt) unit;
            if (!stmt.containsInvokeExpr()) continue;

            InvokeExpr ie = stmt.getInvokeExpr();
            if (!(ie instanceof InstanceInvokeExpr)) continue;
            if (!(ie instanceof VirtualInvokeExpr) && !(ie instanceof InterfaceInvokeExpr)) continue;

            SootMethod target = monoTargets.get(stmt);
            if (target == null) continue;

            if (target.getDeclaringClass().isInterface()) continue;

            SootMethod wrapper = wrapperCache.get(target);
            if (wrapper == null) continue;

            InstanceInvokeExpr iie = (InstanceInvokeExpr) ie;
            Value baseVal = iie.getBase();
            if (!(baseVal instanceof Local)) continue;

            Local base = (Local) baseVal;

            RefType concreteType = target.getDeclaringClass().getType();
            Local castLocal = Jimple.v().newLocal("$mono_recv_" + (castCounter++), concreteType);
            body.getLocals().add(castLocal);

            AssignStmt castStmt = Jimple.v().newAssignStmt(
                castLocal,
                Jimple.v().newCastExpr(base, concreteType)
            );
            units.insertBefore(castStmt, stmt);

            List<Value> newArgs = new ArrayList<>();
            newArgs.add(castLocal);
            newArgs.addAll(iie.getArgs());

            stmt.getInvokeExprBox().setValue(
                Jimple.v().newStaticInvokeExpr(wrapper.makeRef(), newArgs)
            );

            devirtualizedCount++;
            totalDevirtualizedCalls++;
        }

        if (devirtualizedCount > 0) {
            body.validate();
        }
    }
}
