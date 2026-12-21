package su.nsk.iae.edtl.scoping;

import java.util.*;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.xtext.EcoreUtil2;
import org.eclipse.xtext.scoping.IScope;
import org.eclipse.xtext.scoping.Scopes;

import su.nsk.iae.edtl.edtl.*;

public class EdtlScopeProvider extends AbstractEdtlScopeProvider {
    @Override
    public IScope getScope(EObject context, EReference reference) {
        EdtlPackage p = EdtlPackage.eINSTANCE;
        if (reference != p.getPrimaryExpression_V() && reference != p.getPrimaryExpression_Macros() && reference != p.getVarAssign_Variable()) {
            return super.getScope(context, reference);
        }
        Model model = EcoreUtil2.getContainerOfType(context, Model.class);
        if (model == null) {
            return super.getScope(context, reference);
        }
        if (reference == p.getPrimaryExpression_Macros()) {
            return Scopes.scopeFor(model.getMacroses());
        }
        List<EObject> global = new ArrayList<>();
        model.getDeclVarInput().forEach(b -> b.getVarDecls().forEach(d -> {
            if (d.getV() != null) {
                global.add(d.getV());
            }
        }));
        model.getDeclVarOutput().forEach(b -> b.getVarDecls().forEach(d -> {
            if (d.getV() != null) {
                global.add(d.getV());
            }
        }));
        if (reference == p.getVarAssign_Variable()) {
            return Scopes.scopeFor(global);
        }
        global.addAll(model.getAbbrs());
        IScope outer = Scopes.scopeFor(global);
        Macros macro = EcoreUtil2.getContainerOfType(context, Macros.class);
        return macro != null && macro.getArgs() != null ? Scopes.scopeFor(macro.getArgs().getVars(), outer) : outer;
    }
}
