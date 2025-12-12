package com.aldisued.iot.monitoring.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import lombok.NonNull;
import lombok.val;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MeasurementCalculatorService {

  public List<Double> filterByAverageDeviation(@NonNull final List<Double> values, final double deviation) {
    if (deviation < 0 || deviation > 1.0) {
      log.error("Invalid deviation value={} was provided to deviations filter method", deviation);
      throw new IllegalArgumentException("Deviation value must be within [0.0, 1.0] range");
    }
    if (values.isEmpty()) {
      log.warn("Empty list was provided to deviations filter method");
      return Collections.emptyList();
    }

    final double average = calculateAverage(values);
    final double minAcceptedValue = (1.0 - deviation) * average;
    final double maxAcceptedValue = (1.0 + deviation) * average;

    return values.stream()
        .filter(value -> value >= minAcceptedValue)
        .filter(value -> value <= maxAcceptedValue)
        .toList();
  }

  public List<Double> getMovingAverage(final List<Double> values, final int windowSize) {
    if (windowSize < 1) {
      log.error("Too small window size value={} was provided to moving average method", windowSize);
      throw new IllegalArgumentException("Window size must be at least 1");
    }
    if (windowSize > values.size()) {
      log.error("Too big window size value={} was provided to moving average method with value list size={}",
          windowSize, values.size());
      throw new IllegalArgumentException("Window size must be at most " + values.size());
    }
    if (values.isEmpty()) {
      log.warn("Empty list was provided to moving average method");
      return Collections.emptyList();
    }
    if(windowSize == 1) {
      // Special case, we should return the original list
      return new ArrayList<>(values);
    }
    if(windowSize == values.size()) {
      // Special case, we need to return the average of all items
      final double average = calculateAverage(values);
      return List.of(average);
    }

    final List<Double> averageValues = new ArrayList<>();

    final LinkedList<Double> window = new LinkedList<>(values.subList(0, windowSize));
    double windowItemSum = window.stream().collect(Collectors.summingDouble(Double::doubleValue));
    averageValues.add(windowItemSum / windowSize);

    for (int i = windowSize; i < values.size(); i++) {
      final double currentFirstItem = window.pop();
      final double currentLastItem = values.get(i);

      // We deduct the dropped first item and add the new last item instead of summing
      // all items in the window again, this way we need less operations
      windowItemSum -= currentFirstItem;
      windowItemSum += currentLastItem;

      averageValues.add(windowItemSum / windowSize);
    }

    return averageValues;
  }

  private Double calculateAverage(final List<Double> values) {
    return values.stream().collect(Collectors.averagingDouble(Double::doubleValue));
  }

}
