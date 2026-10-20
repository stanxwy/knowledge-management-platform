package com.atguigu.kmp.generator;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.ruoyi.common.core.controller.BaseController;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;

/**
 * 知识库模块 MyBatis-Plus 基础代码生成器。
 */
public final class KmpCodeGenerator
{
    public static void main(String[] args){

        // 数据库凭据只从环境变量读取，避免将密码提交到代码仓库
        // String databaseUrl = System.getenv("KMP_GENERATOR_DB_URL");
        // String databaseUsername = System.getenv("KMP_GENERATOR_DB_USERNAME");
        // String databasePassword = System.getenv("KMP_GENERATOR_DB_PASSWORD");
        final String databaseUrl = "jdbc:mysql://127.0.0.1:3306/kmp?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai";
        final String databaseUsername = "root";
        final String databasePassword = "root";

        String moduleRoot = resolveModuleRoot();

        System.out.println("target module root: " + moduleRoot);

        FastAutoGenerator.create(databaseUrl, databaseUsername, databasePassword)
                .globalConfig(builder -> builder
                        .author("atguigu")
                        .disableOpenDir()
                        .outputDir(moduleRoot + "/src/main/java"))
                .packageConfig(builder -> builder
                        .parent("com.atguigu.kmp")
                        .entity("entity")
                        .mapper("mapper")
                        .service("service")
                        .serviceImpl("service.impl")
                        .controller("controller")

                        // 配置Mapper XML文件生成路径
                        .pathInfo(Collections.singletonMap(
                                OutputFile.xml,
                                moduleRoot + "/src/main/resources/mapper/kmp")))

                .strategyConfig(builder -> builder
                        // 配置需要生成的所有表名
                        .addInclude(
                                "kmp_knowledge_group",
                                "kmp_knowledge_unit",
                                "kmp_knowledge_import_task",
                                "kmp_knowledge_query_session",
                                "kmp_knowledge_auth",
                                "kmp_knowledge_question_cluster",
                                "kmp_knowledge_question_cluster_check_task",
                                "kmp_knowledge_query_log",
                                "kmp_knowledge_faq_log")
                        .addTablePrefix("kmp_")

                        .entityBuilder()
                        .enableLombok()
                        .idType(IdType.AUTO)
                        .logicDeleteColumnName("is_deleted")

                        // 主应用只扫描 com.ruoyi.**.mapper，本模块在 com.atguigu 包下，
                        // 必须给 Mapper 接口加 @Mapper 才能被注册
                        .mapperBuilder()
                        .enableMapperAnnotation()

                        .serviceBuilder()
                        .formatServiceFileName("%sService")
                        .formatServiceImplFileName("%sServiceImpl")

                        .controllerBuilder()
                        .enableRestStyle()
                        .superClass(BaseController.class))
                .execute();
    }

    /**
     * 定位 atguigu-kmp 模块根目录。
     *
     * 从本类编译产物的位置（target/test-classes）逐级向上，找到第一个含 pom.xml 的目录，
     * 因此无论从哪个工作目录启动 main 方法，结果都指向模块自身，不再依赖 user.dir。
     */
    private static String resolveModuleRoot()
    {
        try
        {
            Path path = Paths.get(KmpCodeGenerator.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            while (path != null)
            {
                if (Files.isRegularFile(path.resolve("pom.xml")))
                {
                    return path.toAbsolutePath().toString().replace('\\', '/');
                }
                path = path.getParent();
            }
        }
        catch (Exception ignored)
        {
            // 继续抛出下面的异常，避免把代码写到错误位置
        }
        throw new IllegalStateException("无法定位 atguigu-kmp 模块根目录：向上未找到 pom.xml");
    }
}
