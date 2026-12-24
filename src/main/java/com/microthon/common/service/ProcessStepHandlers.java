package com.microthon.common.service;

import com.microthon.common.provided.ProcessStepHandler;
import com.microthon.common.provided.ProcessType;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;

/** 핸들러를 처리 종류와 단계 번호로 찾음. 순환 참조를 피하려고 앱이 시작된 뒤에 모음 */
@Component
class ProcessStepHandlers implements SmartInitializingSingleton {

  private final ObjectProvider<ProcessStepHandler> provider;
  private Map<ProcessType, TreeMap<Integer, ProcessStepHandler>> handlers = Map.of();

  ProcessStepHandlers(ObjectProvider<ProcessStepHandler> provider) {
    this.provider = provider;
  }

  /** 단계 번호가 잘못되면 앱 시작 실패 */
  @Override
  public void afterSingletonsInstantiated() {
    handlers =
        provider.stream()
            .collect(
                Collectors.groupingBy(
                    ProcessStepHandler::processType,
                    Collectors.toMap(
                        ProcessStepHandlers::validStepNo,
                        handler -> handler,
                        ProcessStepHandlers::rejectDuplicate,
                        TreeMap::new)));
  }

  /** 단계 번호 순서 */
  List<ProcessStepHandler> getHandlers(ProcessType processType) {
    return List.copyOf(handlers.getOrDefault(processType, new TreeMap<>()).values());
  }

  Optional<ProcessStepHandler> findHandler(ProcessType processType, int stepNo) {
    return Optional.ofNullable(handlers.getOrDefault(processType, new TreeMap<>()).get(stepNo));
  }

  private static int validStepNo(ProcessStepHandler handler) {
    if (handler.stepNo() < 1) {
      throw new IllegalStateException("단계 번호는 1부터 시작합니다: " + handler.getClass().getName());
    }
    return handler.stepNo();
  }

  private static ProcessStepHandler rejectDuplicate(
      ProcessStepHandler first, ProcessStepHandler second) {
    throw new IllegalStateException(
        "처리 단계 번호가 겹칩니다: %s %d번 (%s, %s)"
            .formatted(
                first.processType(),
                first.stepNo(),
                first.getClass().getName(),
                second.getClass().getName()));
  }
}
