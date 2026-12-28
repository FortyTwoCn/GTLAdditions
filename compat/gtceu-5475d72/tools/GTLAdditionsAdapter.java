import org.objectweb.asm.tree.*;
import static org.objectweb.asm.Opcodes.*;

/** Move material setup from the mod constructor to the GTCEu registry events. */
final class GTLAdditionsAdapter extends Port {
    static void prepare(ClassNode type) {
        if (!type.name.equals("com/gtladd/gtladditions/GTLAdditions")) return;
        int hooks = 0;
        for (MethodNode method : type.methods) {
            if (!method.name.equals("<init>")) continue;
            if (!method.desc.startsWith("(Lnet/neoforged/bus/api/IEventBus;")) {
                throw new IllegalStateException("Unexpected GTLAdditions constructor " + method.desc);
            }
            InsnList instructions = method.instructions;
            for (AbstractInsnNode node : instructions.toArray()) {
                if (node instanceof FieldInsnNode field && field.name.equals("INSTANCE")
                        && materialInitializer(field.owner)) {
                    instructions.remove(field);
                } else if (node instanceof MethodInsnNode invocation) {
                    if (invocation.name.equals("registerElements")) {
                        instructions.set(node, new InsnNode(POP));
                    } else if (invocation.name.equals("init") && materialInitializer(invocation.owner)) {
                        instructions.remove(node);
                    }
                } else if (node.getOpcode() == RETURN) {
                    instructions.insertBefore(node, new VarInsnNode(ALOAD, 1));
                    instructions.insertBefore(node, call("addBus", "(Lnet/neoforged/bus/api/IEventBus;)V"));
                    hooks++;
                }
            }
        }
        if (hooks != 1) throw new IllegalStateException("Unexpected GTLAdditions event hooks: " + hooks);
    }

    private static boolean materialInitializer(String owner) {
        return owner.endsWith("/GTLAddMaterial") || owner.endsWith("/MaterialModify")
                || owner.endsWith("/GTLMaterials");
    }
}
