package org.example;

import org.example.Kafka.KafkaService;
import org.example.arraysum.ArraySumService;
import org.example.concurrentcache.client.ConcurrentCacheClient;
import org.example.counter.CounterService;
import org.example.loadbalancer.client.LoadBalancerTest;
import org.example.loadbalancer.enums.SearchTypeEnum;
import org.example.pingpong.PingPongGame;
import org.example.pingpong.v2.PingPongGameV2;
import org.example.scheduler.SchedulerService;
import org.example.tinyurl.hash.HashService;
import org.example.tinyurl.hash.impl.DefaultHashService;
import org.example.transfermoney.client.BankServiceClient;
import org.example.workers.WorkerService;

import java.math.BigDecimal;

import static org.example.tinyurl.hash.enums.AlgorithmHashTypeEnum.SHA_256;


public class Main {

    private static final PingPongGame pingPongGame = new PingPongGameV2();
    private static final CounterService counterTask = new CounterService();
    private static final KafkaService kafkaService = new KafkaService();
    private static final ArraySumService arraySumService = new ArraySumService();
    private static final WorkerService workerService = new WorkerService();
    private static final SchedulerService schedulerService = new SchedulerService();
    private static final LoadBalancerTest loadBalancerTest = new LoadBalancerTest(5, SearchTypeEnum.ROUND_ROBIN);
    private static final BankServiceClient bankServiceClient = new BankServiceClient();
    private static final ConcurrentCacheClient concurrentCacheClient = new ConcurrentCacheClient();
    private static final HashService hashService = new DefaultHashService();

    static void main() {
//        pingPongGame.start(5);

        /*counterTask.startCountSynchronized(10000);
        counterTask.startCountAtomic(10000);
        counterTask.startCount(10000);*/

//        kafkaService.process(11);

        /*var array = ArraySumService.createArray(1000);
        arraySumService.singleThreadSum(array);
        arraySumService.multiThreadSum(array);
        arraySumService.multiThreadSum(ArraySumService.createMaxArray(1000));*/

//        workerService.process(5);

//        schedulerService.processDynamic();

//        loadBalancerTest.sendRequestsToLoadBalancer(100);

//        bankServiceClient.sendTransferRequests(1000000, new BigDecimal(10000000));

//        concurrentCacheClient.startParallelRequests(10000000, 200000);
    }
}
