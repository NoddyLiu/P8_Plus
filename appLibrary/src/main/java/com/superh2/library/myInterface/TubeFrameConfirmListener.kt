package com.superh2.library.myInterface

/**
 * 试管扫码信息确认框监听接口
 * @Author Noddy
 */
interface TubeFrameConfirmListener
{
    /**
     * 确认（所有试管扫码信息无误）
     */
    fun clickedOk()

    /**
     * 重新扫描（或补扫）指定位置的试管
     * @param posIndex 试管位置，0~63
     */
    fun clickedRescan(posIndex: Int)

    /**
     * 取消
     */
    fun clickedCancel()
}