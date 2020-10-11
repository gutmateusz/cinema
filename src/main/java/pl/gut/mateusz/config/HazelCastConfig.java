package pl.gut.mateusz.config;

import com.hazelcast.config.*;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dao.Movie;

@EnableCaching
@Profile("!test")
@Configuration
public class HazelCastConfig {

    @Bean
    public Config config() {
        Config config = new Config()
                .setInstanceName("hazelcastInstance")
                .addMapConfig(new MapConfig().setName("customer")
                        .setEvictionConfig(new EvictionConfig()
                                .setEvictionPolicy(EvictionPolicy.LRU)
                                .setSize(1111)
                                .setMaxSizePolicy(MaxSizePolicy.FREE_HEAP_SIZE))
                        .setTimeToLiveSeconds(60 * 60 * 60 * 24))
                .addMapConfig(
                        new MapConfig().setName("movie")
                                .setEvictionConfig(new EvictionConfig()
                                        .setEvictionPolicy(EvictionPolicy.LFU)
                                        .setSize(1111)
                                        .setMaxSizePolicy(MaxSizePolicy.FREE_HEAP_SIZE))
                                .setTimeToLiveSeconds(60 * 60 * 60 * 24));

        config.getSerializationConfig().addDataSerializableFactory(1, id -> id == 1 ? new Customer() : null);
        config.getSerializationConfig().addDataSerializableFactory(2, id -> id == 2 ? new Movie() : null);
        return config;
    }
}
