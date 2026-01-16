//package com.rj.stu.stuManagement.interceptor;
////TODO
//import net.ttddyy.dsproxy.listener.QueryExecutionListener;
//import net.ttddyy.dsproxy.listener.logging.SLF4JLogLevel;
//import net.ttddyy.dsproxy.proxy.ParameterSetOperation;
//
//public class MyPerformanceListener implements QueryExecutionListener {
//
//    @Override
//    public void beforeQuery(ExecutionInfo execInfo, List<QueryInfo> queryInfoList) {
//        // SQL执行前的操作（如记录开始时间）
//        execInfo.putAttribute("startTime", System.currentTimeMillis());
//    }
//
//    @Override
//    public void afterQuery(ExecutionInfo execInfo, List<QueryInfo> queryInfoList) {
//        // SQL执行后的操作（如计算耗时）
//        Long startTime = (Long) execInfo.getAttribute("startTime");
//        long duration = System.currentTimeMillis() - startTime;
//
//        System.out.println("=== SQL 性能统计 ===");
//        System.out.println("SQL: " + queryInfoList.get(0).getQuery());  // 第一条SQL
//        System.out.println("参数: " + extractParams(queryInfoList));
//        System.out.println("耗时: " + duration + "ms");
//    }
//
//    private String extractParams(List<QueryInfo> queryInfoList) {
//        return queryInfoList.stream()
//                .flatMap(q -> q.getParametersList().stream()
//                        .flatMap(params -> params.stream()
//                                .map(ParameterSetOperation::getArgs)
//                                .map(Arrays::toString)
//                        )
//                )
//                .collect(Collectors.joining(", "));
//    }
//}
