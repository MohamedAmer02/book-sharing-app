package com.global.base;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PageResponse<T> {

	private List<T> content;
	private int number;
	private int size;
	private long totalElements;
	private long totalpages;
	private boolean first;
	private boolean last;
}
