package com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** 运行时查找和发行包契约测试共用的 TaCZ 签名。声明本身不加载任何 TaCZ 类。 */
public final class TaczApi {
    private static final String GUN = "com.tacz.guns.api.item.IGun";
    private static final String OPERATOR = "com.tacz.guns.api.entity.IGunOperator";
    private static final String STACK = "Lnet/minecraft/world/item/ItemStack;";
    private static final String LIVING = "Lnet/minecraft/world/entity/LivingEntity;";
    private static final String ID = "Lnet/minecraft/resources/Identifier;";
    private static final String SUPPLIER = "Ljava/util/function/Supplier;";
    private static final String SHOOTER = "com.tacz.guns.entity.shooter.ShooterDataHolder";
    private static final String RELOAD_STATE = "com.tacz.guns.api.entity.ReloadState";
    static final String SHOOT_RESULT = "com.tacz.guns.api.entity.ShootResult";

    public static final Member GUN_ID = method(GUN, "getGunId", "(" + STACK + ")" + ID);
    public static final Member FIRE_MODE = method(GUN, "getFireMode",
            "(" + STACK + ")Lcom/tacz/guns/api/item/gun/FireMode;");
    public static final Member USE_INVENTORY_AMMO = method(GUN, "useInventoryAmmo", "(" + STACK + ")Z");
    public static final Member USE_DUMMY_AMMO = method(GUN, "useDummyAmmo", "(" + STACK + ")Z");
    public static final Member CAN_RELOAD = method("com.tacz.guns.api.item.gun.AbstractGunItem",
            "canReload", "(" + LIVING + STACK + ")Z");
    public static final Member IS_AMMO_OF_GUN = method("com.tacz.guns.api.item.IAmmo",
            "isAmmoOfGun", "(" + STACK + STACK + ")Z");
    public static final Member COMMON_GUN_INDEX = new Member("com.tacz.guns.api.TimelessAPI",
            "getCommonGunIndex", "(" + ID + ")Ljava/util/Optional;", Kind.STATIC_METHOD);
    public static final Member GUN_TYPE = method("com.tacz.guns.resource.index.CommonGunIndex", "getType", "()Ljava/lang/String;");

    public static final Member DATA_HOLDER = operator("getDataHolder", "()" + descriptor(SHOOTER));
    public static final Member CURRENT_GUN = new Member(SHOOTER, "currentGunItem", SUPPLIER, Kind.VARIABLE);
    public static final Member DRAW = operator("draw", "(" + SUPPLIER + ")V");
    public static final Member AIM = operator("aim", "(Z)V");
    public static final Member IS_AIMING = operator("getSynIsAiming", "()Z");
    public static final Member AIM_PROGRESS = operator("getSynAimingProgress", "()F");
    public static final Member SHOOT = operator("shoot", "(" + SUPPLIER + SUPPLIER + ")" + descriptor(SHOOT_RESULT));
    public static final Member BOLT = operator("bolt", "()V");
    public static final Member RELOAD = operator("reload", "()V");
    public static final Member SYNCED_RELOAD = operator("getSynReloadState", "()" + descriptor(RELOAD_STATE));
    public static final Member RELOAD_REMAINING = method(RELOAD_STATE, "getCountDown", "()J");
    public static final Member SHOT_COOLDOWN = operator("getSynShootCoolDown", "()J");
    public static final Member MELEE_COOLDOWN = operator("getSynMeleeCoolDown", "()J");
    public static final Member DRAW_COOLDOWN = operator("getSynDrawCoolDown", "()J");

    private static final String LAZY_OPTIONAL = "cn.sh1rocu.tacz.util.forge.LazyOptional";
    public static final String INVENTORY_SUPPLIER = LAZY_OPTIONAL + "$NonNullSupplier";
    public static final Member LAZY_INVENTORY = new Member(LAZY_OPTIONAL, "of",
            "(" + descriptor(INVENTORY_SUPPLIER) + ")" + descriptor(LAZY_OPTIONAL), Kind.STATIC_METHOD);
    public static final Member INVENTORY_WRAPPER = new Member("cn.sh1rocu.tacz.util.itemhandler.InvWrapper",
            "<init>", "(Lnet/minecraft/world/Container;)V", Kind.CONSTRUCTOR);

    private static final String HURT_EVENT = "com.tacz.guns.api.event.common.EntityHurtByGunEvent";
    private static final String PRE_HIT = HURT_EVENT + "$Pre";
    public static final String BULLET = "com.tacz.guns.entity.EntityKineticBullet";
    public static final String PRE_HIT_CALLBACK = HURT_EVENT + "$PreCallBack";
    // Refabricated 和 updated 的 PRE 字段类型不同，注册方法使用字段声明的类型查找。
    public static final Member PRE_HIT_EVENT = new Member(HURT_EVENT, "PRE", "", Kind.STATIC_FIELD);
    public static final Member ATTACKER = method(PRE_HIT, "getAttacker", "()" + LIVING);
    public static final Member VICTIM = method(PRE_HIT, "getHurtEntity", "()Lnet/minecraft/world/entity/Entity;");
    public static final Member CANCEL_HIT = method(PRE_HIT, "setCanceled", "(Z)V");

    public static final Member MUZZLE_FLASH = renderFlag("model.functional.MuzzleFlashRender", "isSelf");
    public static final Member SHELL = renderFlag("model.functional.ShellRender", "isSelf");
    public static final Member MAIN_HAND_SUBMIT = renderFlag("renderer.item.GunItemRendererWrapper", "IS_MAIN_HAND_SUBMIT");

    private TaczApi() {
    }

    /** 两种移植版的事件总线类型不同，调用方用 PRE 字段的实际声明类型构造签名。 */
    public static Member listenerRegistrationMethod(String eventBus) {
        return method(eventBus, "register", "(Ljava/lang/Object;)V");
    }

    private static Member operator(String name, String descriptor) {
        return method(OPERATOR, name, descriptor);
    }

    private static Member method(String owner, String name, String descriptor) {
        return new Member(owner, name, descriptor, Kind.METHOD);
    }

    private static Member renderFlag(String owner, String name) {
        return new Member("com.tacz.guns.client." + owner, name, "Z", Kind.STATIC_VARIABLE);
    }

    private static String descriptor(String name) {
        return "L" + name.replace('.', '/') + ";";
    }

    public enum Kind {
        METHOD, STATIC_METHOD, CONSTRUCTOR, STATIC_FIELD, VARIABLE, STATIC_VARIABLE
    }

    /** 用 JVM 描述符记录成员签名，供运行时反射和离线类文件检查共用。 */
    public record Member(String owner, String name, String descriptor, Kind kind) {
        public Class<?> ownerClass() throws ClassNotFoundException {
            return Class.forName(owner);
        }

        /** 先按参数类型查找公开方法，再核对返回类型和静态性，避免拿到同名但行为不匹配的成员。 */
        public Method findMethod() throws ReflectiveOperationException {
            Class<?> type = ownerClass();
            MethodType signature = methodType(type, descriptor);
            Method method = type.getMethod(name, signature.parameterArray());
            if (method.getReturnType() != signature.returnType()
                    || Modifier.isStatic(method.getModifiers()) != (kind == Kind.STATIC_METHOD)) {
                throw new NoSuchMethodException(toString());
            }
            return method;
        }

        public Constructor<?> findConstructor() throws ReflectiveOperationException {
            Class<?> type = ownerClass();
            return type.getConstructor(methodType(type, descriptor).parameterArray());
        }

        public Field findStaticField() throws ReflectiveOperationException {
            Field field = ownerClass().getField(name);
            if (!Modifier.isStatic(field.getModifiers())) {
                throw new NoSuchFieldException(toString());
            }
            return field;
        }

        public VarHandle findVariable() throws ReflectiveOperationException {
            Class<?> type = ownerClass();
            Class<?> fieldType = methodType(type, "()" + descriptor).returnType();
            var lookup = MethodHandles.lookup();
            return kind == Kind.STATIC_VARIABLE ? lookup.findStaticVarHandle(type, name, fieldType)
                    : lookup.findVarHandle(type, name, fieldType);
        }

        private MethodType methodType(Class<?> type, String signature) throws ReflectiveOperationException {
            try {
                return MethodType.fromMethodDescriptorString(signature, type.getClassLoader());
            } catch (TypeNotPresentException e) {
                throw new ClassNotFoundException(e.typeName(), e);
            } catch (IllegalArgumentException e) {
                throw new ReflectiveOperationException("Invalid TaCZ descriptor for " + owner + "." + name, e);
            }
        }
    }
}
