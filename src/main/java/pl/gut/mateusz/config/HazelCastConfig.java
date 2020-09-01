package pl.gut.mateusz.config;

import com.hazelcast.config.Config;
import com.hazelcast.config.MapConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HazelCastConfig {

    @Bean
    public Config config() {
        return new Config().setInstanceName("HAZELCAST-1")
                .addMapConfig(new MapConfig().setName("movie"))
                .addMapConfig(new MapConfig().setName("repertoire"))
                .addMapConfig(new MapConfig().setName("customer"));
    }
}
