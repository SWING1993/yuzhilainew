package com.sharker.util

import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.math.BigInteger
import java.security.MessageDigest
import java.util.*

/**
 * @description:
 * @author:  79120
 * @date :   2021/12/1 14:14
 */
object FileExt {

    /**
     * 创建保存的文件夹
     */
    @JvmStatic
    fun createDirectory(downloadPath: String) {
        val dirDirectory = File(downloadPath)
        if (!dirDirectory.exists()) {
            dirDirectory.mkdirs()
        }
    }

    /**
     * 创建一个随机读写
     */
    @JvmStatic
    fun createRAFile(downloadPath: String, fileName: String): RandomAccessFile? {
        //断点读写
        try {
            return RandomAccessFile(createFile(downloadPath, fileName), "rwd")
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return null
    }

    /**
     * 创建一个文件
     *
     * @param downloadPath 路径
     * @param fileName     名字
     * @return 文件
     */
    @JvmStatic
    fun createFile(downloadPath: String, fileName: String): File {
        return File(downloadPath+File.separator+fileName)
    }

    /**
     * 查看一个文件是否存在
     *
     * @param downloadPath 路径
     * @param fileName     名字
     * @return true | false
     */
    @JvmStatic
    fun fileExists(downloadPath: String, fileName: String): Boolean {
        return createFile(downloadPath, fileName).exists()
    }

    /**
     * 删除一个文件
     *
     * @param downloadPath 路径
     * @param fileName     名字
     * @return true | false
     */
    @JvmStatic
    fun delete(downloadPath: String, fileName: String): Boolean {
        return createFile(downloadPath, fileName).delete()
    }

    /**
     * 获取一个文件的MD5
     *
     * @param file 文件
     * @return MD5
     */
    @JvmStatic
    fun getFileMD5(file: File?): String? {
        return try {
            val digest = MessageDigest.getInstance("MD5")
            file?.forEachBlock { buffer, bytesRead ->
                digest.update(buffer, 0, bytesRead)
            }
            val bigInt = BigInteger(1, digest.digest())
            bigInt.toString(16).uppercase(Locale.getDefault())
        } catch (e: IOException) {
            ""
        }
    }
}