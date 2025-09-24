package stas.thermometer.domains;

public class DbConfig
{
    private final String connectionString;
    private final String username;
    private final String password;
    private boolean isTest = false;
    public DbConfig(String connectionString, String username, String password, boolean... isTest) {
        this.connectionString = connectionString;
        this.username = username;
        this.password = password;
        if(isTest.length > 0) {
            this.isTest = isTest[0];
        }
    }
    public String getConnectionString() {
        if(isTest){
            return connectionString;
        }else{
            return connectionString + "?user=" + username + "&password=" + password;
        }
    }
}
