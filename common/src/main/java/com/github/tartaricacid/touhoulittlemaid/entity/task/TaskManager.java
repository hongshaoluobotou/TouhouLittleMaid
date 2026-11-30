package com.github.tartaricacid.touhoulittlemaid.entity.task;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.ILittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.task.IMaidTask;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class TaskManager {
    /**
     * 加载器侧在任务注册早期追加的任务注册器
     */
    private static final List<java.util.function.Consumer<TaskManager>> EXTRA_TASK_REGISTRARS = new java.util.concurrent.CopyOnWriteArrayList<>();

    private static Map<Identifier, IMaidTask> TASK_MAP;
    private static List<IMaidTask> TASK_INDEX;
    private static IMaidTask IDLE_TASK;

    /**
     * 注册一个额外任务注册器（供加载器在任务管理器初始化前调用）
     */
    public static void addExtraTaskRegistrar(java.util.function.Consumer<TaskManager> registrar) {
        EXTRA_TASK_REGISTRARS.add(registrar);
    }

    private TaskManager() {
        if (IDLE_TASK == null) {
            IDLE_TASK = new TaskIdle();
        }
        TASK_MAP = Maps.newHashMap();
        TASK_INDEX = Lists.newArrayList();
    }

    public static void init() {
        TaskManager manager = new TaskManager();
        manager.add(IDLE_TASK);
        manager.add(new TaskAttack());
        manager.add(new TaskBowAttack());
        manager.add(new TaskCrossBowAttack());
        manager.add(new TaskDanmakuAttack());
        manager.add(new TaskTridentAttack());

        // 枪械类模组兼容：注册较早的任务由加载器通过 CompatTaskRegister 追加
        for (java.util.function.Consumer<TaskManager> register : EXTRA_TASK_REGISTRARS) {
            register.accept(manager);
        }

        manager.add(new TaskNormalFarm());
        manager.add(new TaskSugarCane());
        manager.add(new TaskMelon());
        manager.add(new TaskCocoa());
        manager.add(new TaskHoney());
        manager.add(new TaskGrass());
        manager.add(new TaskSnow());
        manager.add(new TaskFeedOwner());
        manager.add(new TaskShears());
        manager.add(new TaskMilk());
        manager.add(new TaskTorch());
        manager.add(new TaskFeedAnimal());
        manager.add(new TaskFishing());
        manager.add(new TaskExtinguishing());
        manager.add(new TaskBoardGames());
        for (ILittleMaid littleMaid : TouhouLittleMaid.EXTENSIONS) {
            littleMaid.addMaidTask(manager);
        }
        TASK_MAP = ImmutableMap.copyOf(TASK_MAP);
        TASK_INDEX = ImmutableList.copyOf(TASK_INDEX);
    }

    /**
     * 获取 Task
     */
    public static Optional<IMaidTask> findTask(Identifier uid) {
        return Optional.ofNullable(TASK_MAP.get(uid));
    }

    /**
     * 默认 Task
     */
    public static IMaidTask getIdleTask() {
        return IDLE_TASK;
    }

    public static Map<Identifier, IMaidTask> getTaskMap() {
        return TASK_MAP;
    }

    public static List<IMaidTask> getTaskIndex() {
        return TASK_INDEX;
    }

    /**
     * 获取非隐藏 Task 列表
     */
    public static List<IMaidTask> getNotHiddenTaskList(EntityMaid maid) {
        List<IMaidTask> result = Lists.newArrayList();
        for (IMaidTask task : TASK_INDEX) {
            if (!task.isHidden(maid)) {
                result.add(task);
            }
        }
        return result;
    }

    /**
     * 注册 Task
     */
    public void add(IMaidTask task) {
        TASK_MAP.put(task.getUid(), task);
        TASK_INDEX.add(task);
    }
}
