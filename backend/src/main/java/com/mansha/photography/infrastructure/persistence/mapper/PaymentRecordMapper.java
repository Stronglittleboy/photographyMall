package com.mansha.photography.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mansha.photography.infrastructure.persistence.entity.PaymentRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 支付记录数据访问接口 - L4原子层数据访问原子
 * 
 * @author Kiro
 * @since 2025-01-03
 */
@Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {

    /**
     * 根据支付流水号查询支付记录
     * 
     * @param paymentNo 支付流水号
     * @return 支付记录
     */
    @Select("SELECT * FROM payment_records WHERE payment_no = #{paymentNo} AND is_deleted = 0")
    PaymentRecord selectByPaymentNo(@Param("paymentNo") String paymentNo);

    /**
     * 根据第三方支付流水号查询支付记录
     * 
     * @param thirdPartyNo 第三方支付流水号
     * @return 支付记录
     */
    @Select("SELECT * FROM payment_records WHERE third_party_no = #{thirdPartyNo} AND is_deleted = 0")
    PaymentRecord selectByThirdPartyNo(@Param("thirdPartyNo") String thirdPartyNo);

    /**
     * 根据订单ID查询支付记录列表
     * 
     * @param orderId 订单ID
     * @return 支付记录列表
     */
    @Select("SELECT * FROM payment_records WHERE order_id = #{orderId} AND is_deleted = 0 ORDER BY created_at DESC")
    List<PaymentRecord> selectByOrderId(@Param("orderId") Long orderId);

    /**
     * 根据订单ID查询成功的支付记录
     * 
     * @param orderId 订单ID
     * @return 成功的支付记录
     */
    @Select("SELECT * FROM payment_records WHERE order_id = #{orderId} AND status = 'SUCCESS' AND is_deleted = 0 ORDER BY created_at DESC LIMIT 1")
    PaymentRecord selectSuccessPaymentByOrderId(@Param("orderId") Long orderId);

    /**
     * 查询超时未支付的记录
     * 
     * @return 超时未支付的记录列表
     */
    @Select("SELECT * FROM payment_records WHERE status = 'PENDING' AND created_at < DATE_SUB(NOW(), INTERVAL 30 MINUTE) AND is_deleted = 0")
    List<PaymentRecord> selectTimeoutPayments();

    /**
     * 批量更新超时支付记录状态为失败
     * 
     * @param paymentIds 支付记录ID列表
     * @return 更新数量
     */
    @Update("<script>" +
            "UPDATE payment_records SET status = 'FAILED', updated_at = NOW() " +
            "WHERE id IN " +
            "<foreach collection='paymentIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int batchUpdateTimeoutPayments(@Param("paymentIds") List<Long> paymentIds);

    /**
     * 统计订单的支付总金额
     * 
     * @param orderId 订单ID
     * @return 支付总金额
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM payment_records WHERE order_id = #{orderId} AND status = 'SUCCESS' AND is_deleted = 0")
    java.math.BigDecimal sumPaidAmountByOrderId(@Param("orderId") Long orderId);

    /**
     * 查询指定时间范围内的支付记录
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 支付记录列表
     */
    @Select("SELECT * FROM payment_records WHERE created_at BETWEEN #{startTime} AND #{endTime} AND is_deleted = 0 ORDER BY created_at DESC")
    List<PaymentRecord> selectByTimeRange(@Param("startTime") java.time.LocalDateTime startTime, 
                                         @Param("endTime") java.time.LocalDateTime endTime);

    /**
     * 统计支付方式使用次数
     * 
     * @return 支付方式统计结果
     */
    @Select("SELECT payment_method, COUNT(*) as count FROM payment_records WHERE status = 'SUCCESS' AND is_deleted = 0 GROUP BY payment_method")
    List<java.util.Map<String, Object>> countByPaymentMethod();
}