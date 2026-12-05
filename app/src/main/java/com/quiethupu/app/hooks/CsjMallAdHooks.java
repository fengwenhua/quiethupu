package com.quiethupu.app.hooks;

import com.quiethupu.app.Feature;
import com.quiethupu.app.HookState;

import java.lang.reflect.Method;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;

/**
 * AD-13 穿山甲商城广告（8.2.76 新增的 adver_creative.csjmall 模块）。
 *
 * <p>H5 的 {@code hupu.adver.openCsjMall} 会走 router
 * {@code huputiyu://ad/csj/mall}，最终落到 {@code HpCsjMallManager.loadCsjMall}：
 * 先请求广告素材，成功后由 {@code showCsjMallPage} 打开
 * {@code CompAdCreativeCsjMallActivity}。
 *
 * <p>本类在加载和展示两层拦截：
 * <ul>
 *   <li>{@code loadCsjMall} 不请求，反射 {@code OnLoadListener.loadFail}，
 *       让 H5 桥接层走失败分支；</li>
 *   <li>{@code showCsjMallPage} 作为兜底不打开页面，回调
 *       {@code OnShowResultListener.showFail}。</li>
 * </ul>
 *
 * <p>回调失败时 proceed，避免调用方一直等不到结果。
 */
final class CsjMallAdHooks {

    private static final String MANAGER =
            "com.hupu.adver_creative.csjmall.HpCsjMallManager";
    private static final String AD_ERROR = "com.hupu.adver_base.constant.AdError";

    private CsjMallAdHooks() {
    }

    static void install(XposedModule module, ClassLoader cl) {
        Feature f = Feature.CSJ_MALL_AD_BLOCK;
        try {
            Class<?> cls = HookKit.findClassOptional(module, f, cl, MANAGER);
            if (cls == null) {
                return;
            }

            Method load = HookKit.findByNameAndArity(cls, "loadCsjMall", 2);
            HookKit.install(module, f, "HpCsjMallManager#loadCsjMall", load,
                    blockLoad(module, f, cl));

            Method show = HookKit.findByNameAndArity(cls, "showCsjMallPage", 3);
            HookKit.install(module, f, "HpCsjMallManager#showCsjMallPage", show,
                    blockShow(module, f));

            HookState.note(f, "商城广告：HpCsjMallManager#loadCsjMall / showCsjMallPage");
        } catch (Throwable t) {
            HookKit.error(module, f.id + " install aborted", t);
            HookState.note(f, "安装异常");
        }
    }

    private static XposedInterface.Hooker blockLoad(XposedModule module, Feature f,
                                                    ClassLoader cl) {
        return chain -> {
            try {
                Object listener = chain.getArg(1);
                if (listener != null && notifyLoadFail(listener, cl)) {
                    HookKit.hit(module, f, "HpCsjMallManager#loadCsjMall blocked");
                    return null;
                }
                HookKit.warn(module, f.id + " csj mall listener notify failed, proceed");
                return chain.proceed();
            } catch (Throwable t) {
                HookKit.error(module, f.id + " intercept error loadCsjMall", t);
                return chain.proceed();
            }
        };
    }

    private static XposedInterface.Hooker blockShow(XposedModule module, Feature f) {
        return chain -> {
            try {
                Object listener = chain.getArg(2);
                if (listener != null && notifyShowFail(listener)) {
                    HookKit.hit(module, f, "HpCsjMallManager#showCsjMallPage blocked");
                    return null;
                }
                HookKit.warn(module, f.id + " csj mall show listener notify failed, proceed");
                return chain.proceed();
            } catch (Throwable t) {
                HookKit.error(module, f.id + " intercept error showCsjMallPage", t);
                return chain.proceed();
            }
        };
    }

    private static boolean notifyLoadFail(Object listener, ClassLoader cl) {
        try {
            Method m = listener.getClass()
                    .getMethod("loadFail", int.class, String.class);
            m.setAccessible(true);
            m.invoke(listener, errorCode(cl),
                    "quiet-hupu: csj mall ad blocked");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean notifyShowFail(Object listener) {
        try {
            Method m = listener.getClass().getMethod("showFail", String.class);
            m.setAccessible(true);
            m.invoke(listener, "quiet-hupu: csj mall ad blocked");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** 取官方 CSJ_MALL_AD_FAIL 的 code；取不到用 -1。 */
    private static int errorCode(ClassLoader cl) {
        try {
            Class<?> errorClass = Class.forName(AD_ERROR, false, cl);
            Object constant = Enum.valueOf(errorClass.asSubclass(Enum.class),
                    "CSJ_MALL_AD_FAIL");
            Object code = errorClass.getMethod("getCode").invoke(constant);
            if (code instanceof Integer) {
                return (Integer) code;
            }
        } catch (Throwable ignored) {
            // 版本变化时允许退化为 -1；调用方只按失败处理。
        }
        return -1;
    }
}
