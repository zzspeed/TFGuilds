package me.totalfreedom.tfguilds.sql;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Locale;
import java.util.logging.Level;
import me.totalfreedom.tfguilds.TFGuilds;
import me.totalfreedom.tfguilds.config.ConfigEntry;

public class SQLDatabase
{

    private Connection connection;
    private final TFGuilds plugin;
    private final boolean mysql;

    public SQLDatabase(TFGuilds plugin)
    {
        this.plugin = plugin;
        String type = ConfigEntry.CONNECTION_TYPE.getString();
        if (type == null || !(type.equalsIgnoreCase("mysql") || type.equalsIgnoreCase("sqlite")))
        {
            throw new IllegalArgumentException("settings.connection must be mysql or sqlite");
        }
        mysql = type.toLowerCase(Locale.ROOT).equals("mysql");
        String password = ConfigEntry.MYSQL_PASSWORD.getString();
        if (password == null)
        {
            password = "";
        }
        try
        {
            if (mysql)
            {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(String.format("jdbc:mysql://%s:%d/%s",
                                ConfigEntry.MYSQL_HOST.getString(),
                                ConfigEntry.MYSQL_PORT.getInteger(),
                                ConfigEntry.MYSQL_DATABASE.getString()),
                        ConfigEntry.MYSQL_USERNAME.getString(),
                        password);
            }
            else
            {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection("jdbc:sqlite:" + new File(plugin.getDataFolder(), "database.db").getAbsolutePath());
            }

            createTables();
            plugin.getLogger().info("Connection to " + (mysql ? "MySQL" : "SQLite") + " established!");
        }
        catch (SQLException | ClassNotFoundException ex)
        {
            close();
            throw new IllegalStateException("Could not initialize the TFGuilds database", ex);
        }
    }

    public Connection getConnection()
    {
        return connection;
    }

    private void createTables() throws SQLException
    {
        executeSchema("CREATE TABLE IF NOT EXISTS `users` (" +
                "`uuid` TEXT," +
                "`tag` BOOLEAN," +
                "`chat` BOOLEAN," +
                "`rowid` INTEGER " + (mysql ? "AUTO_INCREMENT PRIMARY KEY" : "PRIMARY KEY AUTOINCREMENT") + ")");
        executeSchema("CREATE TABLE IF NOT EXISTS `warps` (" +
                "`guild_id` TEXT," +
                "`name` TEXT," +
                "`x` DOUBLE," +
                "`y` DOUBLE," +
                "`z` DOUBLE," +
                "`world` TEXT," +
                "`rowid` INTEGER " + (mysql ? "AUTO_INCREMENT PRIMARY KEY" : "PRIMARY KEY AUTOINCREMENT") + ")");
        executeSchema("CREATE TABLE IF NOT EXISTS `guilds` (" +
                "`id` TEXT," +
                "`name` TEXT," +
                "`owner` TEXT," +
                "`moderators` TEXT," +
                "`members` TEXT," +
                "`tag` TEXT," +
                "`default_rank` TEXT," +
                "`state` INT," +
                "`motd` TEXT," +
                "`x` DOUBLE," +
                "`y` DOUBLE," +
                "`z` DOUBLE," +
                "`world` TEXT," +
                "`creation` LONG," +
                "`usetag` BOOLEAN," +
                "`rowid` INTEGER " + (mysql ? "AUTO_INCREMENT PRIMARY KEY" : "PRIMARY KEY AUTOINCREMENT") + ")");
        executeSchema("CREATE TABLE IF NOT EXISTS `ranks` (" +
                "`guild_id` TEXT," +
                "`name` TEXT," +
                "`members` TEXT," +
                "`rowid` INTEGER " + (mysql ? "AUTO_INCREMENT PRIMARY KEY" : "PRIMARY KEY AUTOINCREMENT") + ")");
    }

    private void executeSchema(String sql) throws SQLException
    {
        try (var statement = connection.prepareStatement(sql))
        {
            statement.execute();
        }
    }

    public void close()
    {
        if (connection != null)
        {
            try
            {
                connection.close();
            }
            catch (SQLException ex)
            {
                plugin.getLogger().log(Level.WARNING, "Could not close the database", ex);
            }
            finally
            {
                connection = null;
            }
        }
    }
}
