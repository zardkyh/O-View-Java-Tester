package com.fpd.demo.service.base;

import java.util.List;

import com.fpd.demo.model.base.FieldErrorDetail;
import com.fpd.demo.model.base.ListResult;
import com.fpd.demo.model.base.CommonResult;
import com.fpd.demo.model.base.SingleResult;


public interface ResponseService {

	<T> SingleResult<T> getSingleResult(T data);
	<T> SingleResult<T> getFailSingleResult(T data, int code, String msg);
	<T> ListResult<T> getListResult(List<T> list);
	CommonResult getSuccessResult();
	CommonResult getSuccessResult(String msg);
	CommonResult getSuccess(int code, String msg);
	CommonResult getFailResult(int code, String msg);
	CommonResult getFailResult(int code, String msg, List<FieldErrorDetail> errors);
}
