# GTLAdditions 对 GTCEu 5475d72 的适配

本目录用于 GTLAdditions 3.2.8Custom-fix3。请按[GTMThings 构建说明](https://github.com/FortyTwoCn/GTMThings/tree/compat/neoforge-1.21.1-269/compat/gtceu-5475d72)检出三个仓库的 `compat/neoforge-1.21.1-269` 分支，并运行共享构建。常规 Gradle 任务保持原有行为。

`tools/GTLAdditionsAdapter.java` 在构建时检查模组构造方法，去掉提前执行的元素和材料初始化，改由 `PortAPI.addBus` 监听 GTCEu 注册事件。注册材料时先应用 MaterialModify，再初始化 GTLAddMaterial。构造方法签名或预期的注入数量不匹配时，构建会停止。

运行时需要与同批生成的 GTMThings 和 GTLCore 配套使用。
