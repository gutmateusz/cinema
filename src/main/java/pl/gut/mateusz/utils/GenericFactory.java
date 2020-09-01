package pl.gut.mateusz.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GenericFactory<K, V extends GenericStrategy<K>> {

    private final List<V> genericStrategies;

    private Map<K, V> strategyMap;

    @PostConstruct
    public void init() {
        strategyMap = genericStrategies
                .stream()
                .collect(Collectors.toMap(
                        GenericStrategy::getType,
                        Function.identity()
                ));
    }

    public V get(K type) {
        return strategyMap.get(type);
    }
}
