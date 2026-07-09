package com.hms.db;

import java.sql.Connection;
import java.sql.SQLException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;
import com.google.gson.Gson;
import java.util.Map;
import java.time.Duration;

public class DBConnection {

	private static HikariDataSource dataSource;

	private static String getSecret(String secretName) {
		try {
			SecretsManagerClient client = SecretsManagerClient.builder()
					.overrideConfiguration(conf -> conf
							.apiCallAttemptTimeout(Duration.ofSeconds(10))
							.apiCallTimeout(Duration.ofSeconds(30)))
					.build();

			GetSecretValueRequest valueRequest = GetSecretValueRequest.builder()
					.secretId(secretName)
					.build();

			GetSecretValueResponse valueResponse = client.getSecretValue(valueRequest);
			return valueResponse.secretString();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	static {
		try {
			String dbUrl = System.getenv("DB_URL");
			String dbUser = System.getenv("DB_USER");
			String dbPass = System.getenv("DB_PASSWORD");

			if (dbUrl == null || dbUser == null || dbPass == null) {
				String secretString = getSecret("hospital/db/credentials");
				if (secretString != null) {
					Gson gson = new Gson();
					Map<String, String> secrets = gson.fromJson(secretString, Map.class);
					dbUrl = secrets.getOrDefault("url", dbUrl);
					dbUser = secrets.getOrDefault("username", dbUser);
					dbPass = secrets.getOrDefault("password", dbPass);
				}
			}

			if (dbUrl == null) dbUrl = "jdbc:mysql://localhost:3306/hospital";
			if (dbUser == null) dbUser = "root";
			if (dbPass == null) dbPass = "wasim";

			HikariConfig config = new HikariConfig();
			config.setJdbcUrl(dbUrl);
			config.setUsername(dbUser);
			config.setPassword(dbPass);
			
			// Cloud-native optimizations for RDS Proxy / AWS
			config.setMaximumPoolSize(10);
			config.setMinimumIdle(2);
			config.setIdleTimeout(30000);
			config.setConnectionTimeout(30000);
			config.setLeakDetectionThreshold(2000);
			config.addDataSourceProperty("cachePrepStmts", "true");
			config.addDataSourceProperty("prepStmtCacheSize", "250");
			config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

			dataSource = new HikariDataSource(config);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static Connection getConn() {
		try {
			return dataSource.getConnection();
		} catch (SQLException e) {
			e.printStackTrace();
			return null;
		}
	}
}
