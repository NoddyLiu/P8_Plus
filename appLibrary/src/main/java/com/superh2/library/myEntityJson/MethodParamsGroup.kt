package com.superh2.library.myEntityJson

/**
 *@Description 方法参数组
 *@Author Noddy
 *@Time 2018/10/29 16:16
 */
class MethodParamsGroup
{
    // 当前选择的组index
    var selectedGroupIndex = 0

    // 20组参数
    var methodParamsGroup = ArrayList<MethodParams>(20)

    companion object
    {
        /**
         * 参数组默认名称：A、B、C ...（最多20组，即A~T）
         * @param index 组索引，从0开始
         */
        fun defaultGroupName(index: Int): String
        {
            return ('A' + index.coerceIn(0, 25)).toString()
        }
    }
}