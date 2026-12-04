package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

@Data
@TableName("mes_customer_order_prop")
public class CustomerOrderProp {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    /** 导入的 Property name，如 Button、Fit、Composition */
    private String propName;

    /** Property value */
    private String propValue;
}
