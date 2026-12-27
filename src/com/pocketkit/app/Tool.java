package com.pocketkit.app;

import android.view.View;

/** 一个工具页：标题、说明、内容视图。 */
public abstract class Tool {

    public abstract String id();

    public abstract String title();

    public abstract String subtitle();

    /** 每次打开都重新构建，避免跨页面残留状态。 */
    public abstract View createView(MainActivity host);
}
