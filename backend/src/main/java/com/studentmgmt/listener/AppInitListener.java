package com.studentmgmt.listener;

import com.studentmgmt.dao.UserDao;
import com.studentmgmt.model.User;
import com.studentmgmt.util.DBUtil;
import com.studentmgmt.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.sql.Driver;
import java.sql.DriverManager;
import java.util.Enumeration;

@WebListener
public class AppInitListener implements ServletContextListener {
    private static final Logger logger = LoggerFactory.getLogger(AppInitListener.class);
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("========== 学生管理系统启动中 ==========");
        try {
            initPasswords();
        } catch (Exception e) {
            logger.error("初始化密码失败，首次登录时会自动升级密码", e);
        }
        logger.info("========== 学生管理系统启动完成 ==========");
    }

    private void initPasswords() {
        UserDao userDao = new UserDao();
        String[][] defaultUsers = {
            {"admin", "123456"},
            {"zhangsan", "123456"},
            {"lisi", "123456"}
        };

        for (String[] pair : defaultUsers) {
            try {
                User user = userDao.findByUsername(pair[0]);
                if (user != null && !PasswordUtil.isBCrypt(user.getPassword())) {
                    String hashed = PasswordUtil.hash(pair[1]);
                    userDao.updatePassword(user.getId(), hashed);
                    logger.info("已升级用户[{}]的密码为BCrypt", pair[0]);
                }
            } catch (Exception e) {
                logger.warn("升级用户[{}]密码失败，登录时会自动升级", pair[0], e);
            }
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("========== 学生管理系统关闭中 ==========");
        DBUtil.destroy();

        // Deregister JDBC drivers to prevent classloader leak
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() == getClass().getClassLoader()) {
                try {
                    DriverManager.deregisterDriver(driver);
                    logger.info("已注销JDBC驱动: {}", driver.getClass().getName());
                } catch (Exception e) {
                    logger.warn("注销JDBC驱动失败", e);
                }
            }
        }

        // Stop MySQL abandoned connection cleanup thread
        try {
            com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
        } catch (Exception e) {
            logger.warn("停止MySQL连接清理线程失败", e);
        }

        logger.info("========== 学生管理系统已关闭 ==========");
    }
}
