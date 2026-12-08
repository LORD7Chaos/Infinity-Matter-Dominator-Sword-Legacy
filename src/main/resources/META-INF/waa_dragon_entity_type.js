
function initializeCoreMod() {
    var Opcodes = Java.type('org.objectweb.asm.Opcodes');
    var VarInsnNode = Java.type('org.objectweb.asm.tree.VarInsnNode');
    return {
        'waa_preserve_dragon_entity_type': {
            'target': {
                'type': 'METHOD',
                'class': 'net.minecraft.world.entity.boss.enderdragon.EnderDragon',
                'methodName': '<init>',
                'methodDesc': '(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V'
            },
            'transformer': function(method) {
                var insns = method.instructions;
                for (var it = insns.iterator(); it.hasNext();) {
                    var insn = it.next();
                    if (insn.getOpcode() !== Opcodes.GETSTATIC) continue;
                    if (String(insn.owner) !== 'net/minecraft/world/entity/EntityType') continue;
                    if (String(insn.desc) !== 'Lnet/minecraft/world/entity/EntityType;') continue;
                    var next = insn.getNext();
                    while (next !== null && next.getOpcode() < 0) next = next.getNext();
                    if (next === null || next.getOpcode() !== Opcodes.ALOAD || next['var'] !== 2) continue;
                    var invoke = next.getNext();
                    while (invoke !== null && invoke.getOpcode() < 0) invoke = invoke.getNext();
                    if (invoke === null || invoke.getOpcode() !== Opcodes.INVOKESPECIAL) continue;

                    insns.set(insn, new VarInsnNode(Opcodes.ALOAD, 1));
                    break;
                }
                return method;
            }
        }
    };
}
