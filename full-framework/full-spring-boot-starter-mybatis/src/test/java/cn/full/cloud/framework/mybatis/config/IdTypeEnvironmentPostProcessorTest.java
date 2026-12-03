package cn.full.cloud.framework.mybatis.config;

import cn.full.cloud.framework.mybatis.core.util.JdbcUtils;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.incrementer.PostgreKeyGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * {@link IdTypeEnvironmentPostProcessor} 的单元测试
 *
 * @author 芋道源码
 */
public class IdTypeEnvironmentPostProcessorTest {

    private static final String ID_TYPE_KEY = "mybatis-plus.global-config.db-config.id-type";

    private final IdTypeEnvironmentPostProcessor processor = new IdTypeEnvironmentPostProcessor();

    @Test
    public void testPostProcessEnvironment_highGoNativeUrl() {
        // 准备参数
        StandardEnvironment environment = buildEnvironment("jdbc:highgo://127.0.0.1:5866/ruoyi-vue-pro", null);

        // 调用
        processor.postProcessEnvironment(environment, null);

        // 断言：与 PostgreSQL 一致，使用序列主键
        assertEquals("INPUT", environment.getProperty(ID_TYPE_KEY));
        assertInstanceOf(PostgreKeyGenerator.class, new YudaoMybatisAutoConfiguration().keyGenerator(environment));
    }

    @Test
    public void testPostProcessEnvironment_gaussDBNativeUrl() {
        // 准备参数
        StandardEnvironment environment = buildEnvironment("jdbc:gaussdb://127.0.0.1:8000/ruoyi-vue-pro", null);

        // 调用
        processor.postProcessEnvironment(environment, null);

        // 断言：GaussDB（PG 兼容模式）与 PostgreSQL 一致，使用序列主键
        assertEquals("INPUT", environment.getProperty(ID_TYPE_KEY));
        assertInstanceOf(PostgreKeyGenerator.class, new YudaoMybatisAutoConfiguration().keyGenerator(environment));
    }

    @Test
    public void testPostProcessEnvironment_openGaussNativeUrl() {
        // 准备参数：openGauss、MogDB 使用 openGauss JDBC 驱动
        StandardEnvironment environment = buildEnvironment("jdbc:opengauss://127.0.0.1:15432/ruoyi-vue-pro", null);

        // 调用
        processor.postProcessEnvironment(environment, null);

        // 断言：与 PostgreSQL 一致，使用序列主键
        assertEquals("INPUT", environment.getProperty(ID_TYPE_KEY));
        assertInstanceOf(PostgreKeyGenerator.class, new YudaoMybatisAutoConfiguration().keyGenerator(environment));
    }

    @Test
    public void testPostProcessEnvironment_oscarUrl() {
        // 准备参数
        StandardEnvironment environment = buildEnvironment("jdbc:oscar://127.0.0.1:2003/OSRDB", null);

        // 调用
        processor.postProcessEnvironment(environment, null);

        // 断言：神通不按 PostgreSQL 处理，使用序列主键（复用 PostgreKeyGenerator）
        assertEquals("INPUT", environment.getProperty(ID_TYPE_KEY));
        assertInstanceOf(PostgreKeyGenerator.class, new YudaoMybatisAutoConfiguration().keyGenerator(environment));
    }

    @Test
    public void testPostProcessEnvironment_notNormalizedNativeUrls() {
        // 海量 Vastbase 原生驱动、PolarDB（兼容 Oracle）未按 PostgreSQL 处理：保持自增主键
        for (String url : Arrays.asList("jdbc:vastbase://127.0.0.1:5432/ruoyi-vue-pro",
                "jdbc:polardb://127.0.0.1:1521/ruoyi-vue-pro")) {
            // 准备参数
            StandardEnvironment environment = buildEnvironment(url, null);

            // 调用
            processor.postProcessEnvironment(environment, null);

            // 断言
            assertEquals("AUTO", environment.getProperty(ID_TYPE_KEY), url);
        }
    }

    @Test
    public void testPostProcessEnvironment_postgresqlUrl() {
        // 准备参数
        StandardEnvironment environment = buildEnvironment("jdbc:postgresql://127.0.0.1:5866/ruoyi-vue-pro", null);

        // 调用
        processor.postProcessEnvironment(environment, null);

        // 断言
        assertEquals("INPUT", environment.getProperty(ID_TYPE_KEY));
        assertInstanceOf(PostgreKeyGenerator.class, new YudaoMybatisAutoConfiguration().keyGenerator(environment));
    }

    @Test
    public void testPostProcessEnvironment_mysqlUrl() {
        // 准备参数
        StandardEnvironment environment = buildEnvironment("jdbc:mysql://127.0.0.1:3306/ruoyi-vue-pro", null);

        // 调用
        processor.postProcessEnvironment(environment, null);

        // 断言：MySQL 保持自增主键
        assertEquals("AUTO", environment.getProperty(ID_TYPE_KEY));
    }

    @Test
    public void testPostProcessEnvironment_highGoNativeUrlWithExplicitConfig() {
        // 准备参数：用户显式配置主键策略
        Map<String, Object> explicit = new HashMap<>();
        explicit.put(ID_TYPE_KEY, "ASSIGN_ID");
        StandardEnvironment environment = buildEnvironment("jdbc:highgo://127.0.0.1:5866/ruoyi-vue-pro", explicit);

        // 调用
        processor.postProcessEnvironment(environment, null);

        // 断言：不覆盖用户配置
        assertEquals("ASSIGN_ID", environment.getProperty(ID_TYPE_KEY));
    }

    @Test
    public void testGetDbType_normalizePostgreSQLCompatible() {
        // 按 PostgreSQL 处理：瀚高、openGauss（MogDB）、GaussDB 的原生驱动
        assertEquals(DbType.POSTGRE_SQL, JdbcUtils.getDbType("jdbc:highgo://127.0.0.1:5866/ruoyi-vue-pro"));
        assertEquals(DbType.POSTGRE_SQL, JdbcUtils.getDbType("jdbc:opengauss://127.0.0.1:15432/ruoyi-vue-pro"));
        assertEquals(DbType.POSTGRE_SQL, JdbcUtils.getDbType("jdbc:gaussdb://127.0.0.1:8000/ruoyi-vue-pro"));
        assertEquals(DbType.POSTGRE_SQL, JdbcUtils.getDbType("jdbc:postgresql://127.0.0.1:5432/ruoyi-vue-pro"));
        // 保持 MyBatis Plus 的识别结果
        assertEquals(DbType.MYSQL, JdbcUtils.getDbType("jdbc:mysql://127.0.0.1:3306/ruoyi-vue-pro"));
        assertEquals(DbType.KINGBASE_ES, JdbcUtils.getDbType("jdbc:kingbase8://127.0.0.1:54321/test"));
        assertEquals(DbType.DM, JdbcUtils.getDbType("jdbc:dm://127.0.0.1:5236?schema=RUOYI_VUE_PRO"));
        assertEquals(DbType.VASTBASE, JdbcUtils.getDbType("jdbc:vastbase://127.0.0.1:5432/ruoyi-vue-pro"));
        assertEquals(DbType.OSCAR, JdbcUtils.getDbType("jdbc:oscar://127.0.0.1:2003/OSRDB"));
        // PolarDB：MyBatis Plus 识别为 POLARDB，不按 PostgreSQL 处理
        assertEquals(DbType.POLARDB, JdbcUtils.getDbType("jdbc:polardb://127.0.0.1:1521/ruoyi-vue-pro"));
    }

    private static StandardEnvironment buildEnvironment(String url, Map<String, Object> extra) {
        Map<String, Object> properties = new HashMap<>();
        properties.put("spring.datasource.dynamic.primary", "master");
        properties.put("spring.datasource.dynamic.datasource.master.url", url);
        properties.put(ID_TYPE_KEY, "NONE");
        if (extra != null) {
            properties.putAll(extra);
        }
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().addLast(new MapPropertySource("test", properties));
        return environment;
    }

}
